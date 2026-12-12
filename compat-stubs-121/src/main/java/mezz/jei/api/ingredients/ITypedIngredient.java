package mezz.jei.api.ingredients; import java.util.Optional; public interface ITypedIngredient<T> { T getIngredient(); Optional<?> getItemStack(); }
