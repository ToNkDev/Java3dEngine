package org.example.entities;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.texture.Texture;

import java.util.ArrayList;
import java.util.HashSet;

public class block {
    private Material mat;
    public Geometry geom;
    public AssetManager aM;
    public ArrayList<Vector3f> neighbourPositions = new ArrayList<>();
    int[][] directions = {
            {1,0,0},
            {-1,0,0},
            {0,1,0},
            {0,-1,0},
            {0,0,1},
            {0,0,-1}
    };

    public boolean isEnclosed(ArrayList<block> blockList, HashSet<Vector3f> positions){
        Vector3f pos = this.getPos();
        for (int[] dir : directions){
            Vector3f neighbourPos = new Vector3f(
                    pos.x+dir[0],
                    pos.y+dir[1],
                    pos.z+dir[2]
            );
            if (!positions.contains(neighbourPos)){
                return false;
            }
        }
        return true;
    }

    private void setTexture(String path){
        Texture tex = aM.loadTexture(path);
        tex.setMagFilter(Texture.MagFilter.Nearest);
        tex.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        mat = new Material(aM,"Common/MatDefs/Light/Lighting.j3md");
        mat.setTexture("DiffuseMap", tex);
        geom.setMaterial(mat);
    }

    public Vector3f getPos(){
        return geom.getLocalTranslation();
    }

    public void changeClr(ColorRGBA clr) {
        mat.setColor("Diffuse", clr);
        mat.setColor("Ambient", clr.mult(0.5f));
    }

    public block(String texture_path, Vector3f pos, AssetManager am){
        aM = am;
        Box box = new Box(0.5f,0.5f,0.5f);
        geom = new Geometry("Box", box);
        geom.move(pos);

        // Set texture and material
        setTexture(texture_path);

        // Populate neighbour positions
        for(int[] dir : directions){
            Vector3f nPos = new Vector3f(
                    pos.x + dir[0],
                    pos.y + dir[1],
                    pos.z + dir[2]
            );
            neighbourPositions.add(nPos);
        }
    }
}
