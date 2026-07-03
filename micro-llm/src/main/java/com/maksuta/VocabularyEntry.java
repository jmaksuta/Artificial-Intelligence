package com.maksuta;

public class VocabularyEntry {
    private final Object object;

    public Object get() {
        return object;
    }

    public VocabularyEntry(Object object) {
        this.object = object;
    }

    @Override
    public boolean equals(Object obj) {
        boolean result = super.equals(obj);
        if (obj instanceof VocabularyEntry) {
            VocabularyEntry other = (VocabularyEntry) obj;
            result = this.toString().equals(other.toString());
        } else {
            result = this.toString().equals(obj.toString());
        }
        return result;
    }

    @Override
    public String toString() {
        return object.toString();
    }

}
