package org.example.ui_elements;
import com.jme3.asset.*;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioKey;
import com.jme3.audio.AudioNode;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.input.InputManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.Ray;
import com.jme3.post.FilterPostProcessor;
import com.jme3.renderer.Caps;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.shader.ShaderGenerator;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.jme3.texture.Texture;
import com.jme3.ui.Picture;
import org.example.entities.*;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.app.SimpleApplication;

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class inv_label extends BitmapText {
    public String val;
    public inv_label(BitmapFont font,String text,float x, float y, float z,String v) {
        super(font);
        super.setText(text);
        super.setLocalTranslation(x,y,z);
        super.setColor(ColorRGBA.Red);
        super.setSize(font.getCharSet().getRenderedSize());
        this.val = v;
    }
    public void setClr(ColorRGBA clr){
        super.setColor(clr);
    }

}
