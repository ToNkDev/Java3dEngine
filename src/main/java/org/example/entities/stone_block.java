package org.example.entities;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;

public class stone_block extends block{
    public static final String texture = "textures/stone.png";
    public stone_block(Vector3f pos, AssetManager am) {
        super(texture, pos, am);
    }
}
