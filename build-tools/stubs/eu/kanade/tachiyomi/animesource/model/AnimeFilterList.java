package eu.kanade.tachiyomi.animesource.model;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/** Compile-time stand-in: the real class is a List<AnimeFilter<?>>. */
public class AnimeFilterList implements Iterable<AnimeFilter<?>> {
    private final List<AnimeFilter<?>> filters;

    public AnimeFilterList(AnimeFilter<?>... filters) {
        this.filters = Arrays.asList(filters);
    }

    @Override
    public Iterator<AnimeFilter<?>> iterator() {
        return filters.iterator();
    }
}
