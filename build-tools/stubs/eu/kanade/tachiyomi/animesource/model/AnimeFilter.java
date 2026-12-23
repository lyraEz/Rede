package eu.kanade.tachiyomi.animesource.model;

/** Compile-time stand-in matching the real extensions-lib API subset we use. */
public abstract class AnimeFilter<T> {
    private final String name;
    private T state;

    protected AnimeFilter(String name, T state) {
        this.name = name;
        this.state = state;
    }

    public String getName() { return name; }
    public T getState() { return state; }
    public void setState(T state) { this.state = state; }

    public abstract static class Select<V> extends AnimeFilter<Integer> {
        private final V[] values;

        protected Select(String name, V[] values, int state) {
            super(name, state);
            this.values = values;
        }

        public V[] getValues() { return values; }
    }
}
