package dev.emi.emi.api; public interface EmiRegistry { <T> void addDragDropHandler(Class<T> clazz, EmiDragDropHandler<T> handler); }
