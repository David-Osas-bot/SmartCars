package com.smartcars.browse;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Saved car ids for the current visitor, in the order they were saved.
 * TODO: replace with a database table keyed by user; this is lost when the session ends.
 */
@Component
@SessionScope
public class Wishlist {

    private final Set<Long> ids = new LinkedHashSet<>();

    public synchronized void add(long id) { ids.add(id); }

    public synchronized void remove(long id) { ids.remove(id); }

    public synchronized boolean contains(long id) { return ids.contains(id); }

    public synchronized List<Long> ids() { return List.copyOf(ids); }
}
