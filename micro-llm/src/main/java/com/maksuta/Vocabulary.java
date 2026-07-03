package com.maksuta;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class Vocabulary {

    private List<VocabularyEntry> entries;

    private final Map<Object, Integer> objectToInt;
    private final Map<Integer, Object> intToObject;

    public Vocabulary(List<VocabularyEntry> entries) {
        this();
        this.entries = entries;
        init();
    }

    private Vocabulary() {
        super();
        this.objectToInt = new HashMap<>();
        this.intToObject = new HashMap<>();
        this.entries = new LinkedList<>();
        init();
    }

    public Vocabulary(Object... objects) {
        this();
        for (Object object : objects) {
            this.entries.add(new VocabularyEntry(object));
        }
        init();
    }

    public int size() {
        return entries.size();
    }

    public int getIndex(Object object) {
        return getIndex(object, -1);
    }

    public int getIndex(Object object, int defaultValue) {
        return objectToInt.getOrDefault(object, defaultValue);
    }

    public Object getObject(int index) {
        return getObject(index, null);
    }

    public Object getObject(int index, Object defaultValue) {
        return intToObject.getOrDefault(index, new VocabularyEntry(defaultValue));
    }

    private void init() {
        for (int i = 0; i < this.entries.size(); i++) {
            VocabularyEntry c = this.entries.get(i);
            objectToInt.put(c.get(), i);
            intToObject.put(i, c.get());
        }
    }

}
