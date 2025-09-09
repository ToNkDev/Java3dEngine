package org.example.entities;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;

public class grass_block extends block{
    public static final String texture = "textures/grass.png";
    public grass_block(Vector3f pos, AssetManager am) {
        super(texture, pos, am);
    }
}
