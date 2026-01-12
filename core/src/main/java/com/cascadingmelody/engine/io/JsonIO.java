package com.cascadingmelody.engine.io;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public final class JsonIO {
    public String readInternalText(String path) {
        FileHandle fh = Gdx.files.internal(path);
        if (!fh.exists()) {
            throw new IllegalStateException("Missing internal file: " + path);
        }
        return fh.readString("UTF-8");
    }
}
