package dev.emi.emi.api; import dev.emi.emi.api.stack.EmiIngredient; public interface EmiDragDropHandler<T> { boolean dropStack(T screen, EmiIngredient stack, int x, int y); }
