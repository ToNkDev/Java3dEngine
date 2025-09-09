package org.example.entities;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;

public class planks_block extends block{
    public static final String texture = "textures/planks.png";
    public planks_block(Vector3f pos, AssetManager am) {
        super(texture, pos, am);
    }
}
