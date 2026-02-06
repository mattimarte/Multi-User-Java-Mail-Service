package com.client.Model;

import java.util.List;

public class Obj {
    private final int id;
    private final String name;
    private final List<String> tags;
    private final List<String> elements;

    public Obj(int id, String name, List<String> tags, List<String> elements) {
        this.id = id;
        this.name = name;
        this.tags = tags;
        this.elements = elements;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getTags() {
        return tags;
    }

    public List<String> getElements() {
        return elements;
    }
}
