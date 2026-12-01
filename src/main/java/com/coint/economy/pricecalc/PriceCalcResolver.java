package com.coint.economy.pricecalc;

import com.coint.economy.trade.ItemNames;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recipe-tree price calculator for the ATM10 stack.
 *
 * <p>The GTO original walked EMI's recipe manager on the client. EMI/JEI are client-only, so the
 * ATM port resolves against the server's {@link RecipeManager}: every vanilla/NeoForge recipe that
 * exposes {@link Recipe#getIngredients()} and a result item can be priced, including Mekanism,
 * AE2, Immersion and most other ATM mods. Recipes that hide their inputs simply end up in
 * {@link Status#MISSING_BASE} and are priced by hand.</p>
 *
 * <p>All prices are display gluons per one item, exactly like {@code computed_prices.json}.</p>
 */
public final class PriceCalcResolver {

    public enum Status {
        SUCCESS, MISSING_BASE, CHOICE, CYCLE, DEPTH_LIMIT, INVALID_RECIPE, UNSUPPORTED
    }

    /** One recipe the player can pick when several recipes produce the same item. */
    public record Choice(String recipeId, String summary, int outputCount) {}

    private record Option(ItemStack stack, int count) {}

    private record Input(List<Option> options) {}

    public record Resolution(Status status, double price, String recipeId, String detail,
                             String itemId, String preferenceKey, List<Choice> choices) {
        static Resolution success(double price, String recipeId) {
            return new Resolution(Status.SUCCESS, price, recipeId, "", "", "", List.of());
        }

        static Resolution failure(Status status, String detail) {
            return new Resolution(status, 0D, "", detail, "", "", List.of());
        }

        static Resolution missing(String itemId) {
            return new Resolution(Status.MISSING_BASE, 0D, "", itemId, itemId, itemId, List.of());
        }

        static Resolution choice(String itemId, List<Choice> choices) {
            return new Resolution(Status.CHOICE, 0D, "", "", itemId, itemId, List.copyOf(choices));
        }
    }

    private static final int MAX_CANDIDATES = 10;
    private static final int MAX_ALTERNATIVES = 12;

    private final RecipeManager recipes;
    private final net.minecraft.core.RegistryAccess registries;

    private final Map<Item, List<RecipeHolder<?>>> index = new HashMap<>();
    private boolean indexBuilt;
    private final Map<String, Resolution> memo = new HashMap<>();
    private final Map<String, PriceCalcResultEntry> staged = new LinkedHashMap<>();
    private final Set<String> path = new HashSet<>();

    private int budget = 20_000;

    public PriceCalcResolver(MinecraftServer server) {
        this.recipes = server.getRecipeManager();
        this.registries = server.registryAccess();
    }

    public Map<String, PriceCalcResultEntry> stagedResults() {
        return new LinkedHashMap<>(staged);
    }

    public Resolution resolve(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return Resolution.failure(Status.UNSUPPORTED, "Пустой предмет");
        }
        ResourceLocation rl = ResourceLocation.tryParse(itemId);
        if (rl == null) return Resolution.failure(Status.UNSUPPORTED, "Некорректный id: " + itemId);
        Item item = BuiltInRegistries.ITEM.get(rl);
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return Resolution.failure(Status.UNSUPPORTED, "Неизвестный предмет: " + itemId);
        }
        return resolveUnit(new ItemStack(item), 0);
    }

    private Resolution resolveUnit(ItemStack stack, int depth) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (depth > PriceCalcStorage.getMaxDepth()) {
            return Resolution.failure(Status.DEPTH_LIMIT,
                    "Превышена глубина дерева возле " + id);
        }
        if (--budget <= 0) {
            return Resolution.failure(Status.DEPTH_LIMIT, "Слишком большое дерево рецептов");
        }

        Double base = PriceCalcStorage.getItemUnitPrice(ResourceLocation.parse(id));
        if (base != null && Double.isFinite(base) && base >= 0D) {
            return Resolution.success(base, "base");
        }

        PriceCalcStorage.ComputedPrice computed = PriceCalcStorage.getComputedPrice(id);
        if (computed != null && Double.isFinite(computed.price) && computed.price >= 0D) {
            return Resolution.success(computed.price, computed.recipeId);
        }

        Resolution cached = memo.get(id);
        if (cached != null) return cached;
        if (!path.add(id)) {
            return Resolution.failure(Status.CYCLE, "Цикл рецептов возле " + id);
        }

        Resolution result;
        try {
            List<RecipeHolder<?>> candidates = candidates(stack.getItem());
            if (candidates.isEmpty()) {
                result = Resolution.missing(id);
            } else {
                RecipeHolder<?> chosen = null;
                if (candidates.size() == 1) {
                    chosen = candidates.get(0);
                } else {
                    String preferred = PriceCalcStorage.getPreferredRecipe(id);
                    if (preferred != null) {
                        chosen = findByRecipeId(candidates, preferred);
                        if (chosen == null) PriceCalcStorage.removePreferredRecipe(id);
                    }
                    if (chosen == null) {
                        List<Choice> choices = new ArrayList<>();
                        for (RecipeHolder<?> candidate : candidates) choices.add(toChoice(candidate));
                        return Resolution.choice(id, choices);
                    }
                }

                Resolution resolved = resolveRecipe(chosen, stack, depth + 1);
                if (resolved.status() == Status.SUCCESS) {
                    memo.put(id, resolved);
                    staged.put(id, new PriceCalcResultEntry(resolved.price(),
                            resolved.recipeId()));
                }
                result = resolved;
            }
        } finally {
            path.remove(id);
        }
        return result;
    }

    private Resolution resolveRecipe(RecipeHolder<?> holder, ItemStack target, int depth) {
        Recipe<?> recipe = holder.value();
        double total = 0D;
        for (Input input : inputs(recipe)) {
            Resolution part = resolveInput(input, depth);
            if (part.status() != Status.SUCCESS) return part;
            total += part.price();
        }

        ItemStack output = recipe.getResultItem(registries);
        if (output == null || output.isEmpty() || output.getItem() != target.getItem()) {
            return Resolution.failure(Status.INVALID_RECIPE, recipeId(holder));
        }
        int count = Math.max(1, output.getCount());
        double unit = total / count;
        if (!Double.isFinite(unit) || unit < 0D) {
            return Resolution.failure(Status.INVALID_RECIPE, recipeId(holder));
        }
        return Resolution.success(unit, recipeId(holder));
    }

    private Resolution resolveInput(Input input, int depth) {
        if (input == null || input.options().isEmpty()) return Resolution.success(0D, "empty");
        Resolution best = null;
        Resolution firstFailure = null;
        int tried = 0;
        for (Option option : input.options()) {
            if (option.stack() == null || option.stack().isEmpty()) continue;
            if (tried++ >= MAX_ALTERNATIVES) break;
            Resolution part = resolveUnit(option.stack().copyWithCount(1), depth + 1);
            if (part.status() == Status.SUCCESS) {
                double value = part.price() * Math.max(1, option.count());
                if (best == null || value < best.price()) {
                    best = Resolution.success(value, part.recipeId());
                }
            } else if (firstFailure == null) {
                firstFailure = part;
            }
        }
        if (best != null) return best;
        return firstFailure != null ? firstFailure
                : Resolution.failure(Status.UNSUPPORTED, "Нет вариантов ингредиента");
    }

    /** Vanilla ingredients, with a Mekanism fallback because its recipes do not expose them. */
    private List<Input> inputs(Recipe<?> recipe) {
        List<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients != null && !ingredients.isEmpty()) {
            List<Input> out = new ArrayList<>(ingredients.size());
            for (Ingredient ingredient : ingredients) {
                if (ingredient == null || ingredient.isEmpty()) continue;
                List<Option> options = new ArrayList<>();
                ItemStack[] items = ingredient.getItems();
                if (items != null) {
                    for (ItemStack stack : items) {
                        if (stack == null || stack.isEmpty()) continue;
                        options.add(new Option(stack.copyWithCount(1),
                                Math.max(1, stack.getCount())));
                    }
                }
                if (!options.isEmpty()) out.add(new Input(List.copyOf(options)));
            }
            return out;
        }
        return mekanismInputs(recipe);
    }

    /**
     * Mekanism machine recipes implement {@code getInput()} returning an {@code ItemStackIngredient}
     * instead of {@code getIngredients()}. Read it reflectively so the economy does not need a
     * compile dependency on Mekanism.
     */
    private List<Input> mekanismInputs(Recipe<?> recipe) {
        if (recipe == null || !recipe.getClass().getName().startsWith("mekanism.")) return List.of();
        try {
            Object ingredient = invokeNoArgs(recipe, "getInput", "getItemInput", "getInputDefinition");
            if (ingredient == null) return List.of();
            Object representations = invokeNoArgs(ingredient, "getRepresentations", "getChoices");
            if (!(representations instanceof Iterable<?> iterable)) return List.of();
            List<Option> options = new ArrayList<>();
            for (Object element : iterable) {
                if (!(element instanceof ItemStack stack) || stack.isEmpty()) continue;
                int count = 1;
                try {
                    Object needed = invokeOneArg(ingredient, "getNeededAmount", stack);
                    if (needed instanceof Number number) count = Math.max(1, number.intValue());
                } catch (Throwable ignored) {
                    // default 1
                }
                options.add(new Option(stack.copyWithCount(1), count));
            }
            return options.isEmpty() ? List.of() : List.of(new Input(List.copyOf(options)));
        } catch (Throwable ignored) {
            return List.of();
        }
    }

    private static Object invokeNoArgs(Object target, String... names) {
        for (String name : names) {
            try {
                var method = target.getClass().getMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static Object invokeOneArg(Object target, String name, Object argument) {
        try {
            for (var method : target.getClass().getMethods()) {
                if (!method.getName().equals(name) || method.getParameterCount() != 1) continue;
                method.setAccessible(true);
                return method.invoke(target, argument);
            }
        } catch (Throwable ignored) {
            // best effort
        }
        return null;
    }

    /* --------------------------------------------------------------- recipes */

    private List<RecipeHolder<?>> candidates(Item item) {
        buildIndex();
        return index.getOrDefault(item, List.of());
    }

    /** One pass over every recipe; far cheaper than rescanning for every tree node. */
    private void buildIndex() {
        if (indexBuilt) return;
        indexBuilt = true;
        for (RecipeHolder<?> holder : recipeHolders()) {
            Recipe<?> recipe = holder.value();
            if (recipe == null) continue;
            try {
                if (inputs(recipe).isEmpty()) continue;
                ItemStack output = recipe.getResultItem(registries);
                if (output == null || output.isEmpty()) continue;
                List<RecipeHolder<?>> list =
                        index.computeIfAbsent(output.getItem(), k -> new ArrayList<>());
                if (list.size() < MAX_CANDIDATES) list.add(holder);
            } catch (Throwable ignored) {
                // A broken/unsupported recipe must not stop the whole index.
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<RecipeHolder<?>> recipeHolders() {
        Object all = recipes.getRecipes();
        if (all instanceof List<?> list) {
            return (List<RecipeHolder<?>>) list;
        }
        return List.copyOf((java.util.Collection<RecipeHolder<?>>) all);
    }

    private static RecipeHolder<?> findByRecipeId(List<RecipeHolder<?>> list, String recipeId) {
        for (RecipeHolder<?> holder : list) {
            if (recipeId(holder).equals(recipeId)) return holder;
        }
        return null;
    }

    private static String recipeId(RecipeHolder<?> holder) {
        try {
            ResourceLocation id = holder.id();
            return id == null ? holder.value().getClass().getSimpleName() : id.toString();
        } catch (Throwable ignored) {
            return holder.value().getClass().getSimpleName();
        }
    }

    private Choice toChoice(RecipeHolder<?> holder) {
        Recipe<?> recipe = holder.value();
        StringBuilder summary = new StringBuilder();
        int shown = 0;
        for (Input input : inputs(recipe)) {
            if (input.options().isEmpty()) continue;
            if (shown >= 5) {
                summary.append("…");
                break;
            }
            Option first = input.options().get(0);
            if (shown > 0) summary.append(", ");
            summary.append(Math.max(1, first.count())).append("× ")
                    .append(ItemNames.display(first.stack()));
            shown++;
        }
        ItemStack output = recipe.getResultItem(registries);
        int count = output == null || output.isEmpty() ? 1 : Math.max(1, output.getCount());
        return new Choice(recipeId(holder), summary.toString(), count);
    }
}
