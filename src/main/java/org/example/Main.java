package org.example;
import com.jme3.asset.*;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioKey;
import com.jme3.audio.AudioNode;
import com.jme3.collision.CollisionResult;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.system.AppSettings;
import org.example.ui_elements.*;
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

public class Main extends SimpleApplication {
    public static void main(String[] args) {
       Main app = new Main();

        AppSettings settings = new AppSettings(true);
        settings.setWidth(1280);
        settings.setHeight(720);
        app.setSettings(settings);
        app.setShowSettings(false);;
        app.start();

    }
    DirectionalLight mainLight;
    public static block selectedBlock;
    public static Class<?extends block> buildingBlock;
    public static ArrayList<Geometry> rootNodeQueue = new ArrayList<>();
    public static ArrayList<block> blockStorage = new ArrayList<>();
    public static HashSet<Vector3f> blockPositions = new HashSet<>();
    public static HashMap<Vector3f,block> blockMap = new HashMap<>();
    public static HashSet<Vector3f> deletedPositions = new HashSet<>();
    public static ArrayList<inv_label> inv_block_vals = new ArrayList<>();
    public static Vector3f lastBlockPos;

    public static AudioNode breakSound;
    public static AudioNode placeSound;

    public ActionListener actionListener = new ActionListener() {
        @Override
        public void onAction(String s, boolean b, float v) {
            if(s.equals("LeftClick") && b){
               if(selectedBlock!=null){
                   deletedPositions.add(selectedBlock.getPos());
                   rootNode.detachChild(selectedBlock.geom);
                   blockPositions.remove(selectedBlock.getPos().clone());
                   rootNodeQueue.remove(selectedBlock.geom);
                   breakSound.playInstance();
                   for(Vector3f pos : selectedBlock.neighbourPositions){
                       block n = blockMap.get(pos);
                       if(n!=null && !rootNode.hasChild(n.geom) && !deletedPositions.contains(n.getPos())){
                           if(!n.isEnclosed(blockStorage,blockPositions)){
                               rootNode.attachChild(n.geom);
                           }
                       }
                   }
               }
            }
            if(s.equals("RightClick") && b){
                if (selectedBlock!=null){
                    Vector3f contactPoint = lastBlockPos;
                    Vector3f offset = new Vector3f();

                    Vector3f blockCenter = selectedBlock.getPos();
                    Vector3f dir = contactPoint.subtract(blockCenter);
                    placeSound.playInstance();
                    if (Math.abs(dir.x) > Math.abs(dir.y) && Math.abs(dir.x) > Math.abs(dir.z)) {
                        if (dir.x >= 0) offset = new Vector3f(1,0,0);  // Right face
                        else offset = new Vector3f(-1,0,0);           // Left face
                    } else if (Math.abs(dir.y) > Math.abs(dir.x) && Math.abs(dir.y) > Math.abs(dir.z)) {
                        if (dir.y >= 0) offset = new Vector3f(0,1,0); // Top face
                        else offset = new Vector3f(0,-1,0);           // Bottom face
                    } else {
                        if (dir.z >= 0) offset = new Vector3f(0,0,1); // Front face
                        else offset = new Vector3f(0,0,-1);           // Back face
                    }
                    Vector3f newPos = selectedBlock.getPos().add(offset);
                    try {
                        createBlock("textures/testTex.png", newPos, assetManager, buildingBlock);
                    } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }

                    rootNode.attachChild(blockMap.get(newPos).geom); // Add it to the scene immediately
                }
            }
            if(s.equals("ONE") && b){
                for(inv_label label : inv_block_vals){
                    if(label.val.equals("test_block")){
                        buildingBlock = test_block.class;
                        label.setClr(ColorRGBA.Orange);
                    }else{
                        label.setClr(ColorRGBA.Red);
                    }
                }
            }
            if(s.equals("TWO") && b){
                for(inv_label label : inv_block_vals){
                    if(label.val.equals("grass_block")){
                        buildingBlock = grass_block.class;
                        label.setClr(ColorRGBA.Orange);
                    }else{
                        label.setClr(ColorRGBA.Red);
                    }
                }
            }
            if(s.equals("THREE") && b){
                for(inv_label label : inv_block_vals){
                    if(label.val.equals("stone_block")){
                        buildingBlock = stone_block.class;
                        label.setClr(ColorRGBA.Orange);
                    }else{
                        label.setClr(ColorRGBA.Red);
                    }
                }
            }
            if(s.equals("FOUR") && b){
                for(inv_label label : inv_block_vals){
                    if(label.val.equals("planks_block")){
                        buildingBlock = planks_block.class;
                        label.setClr(ColorRGBA.Orange);
                    }else{
                        label.setClr(ColorRGBA.Red);
                    }
                }
            }
        }
    };

    public static void createBlock(String t_path,Vector3f pos,AssetManager am, Class<? extends block> blockClass) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        block to_add = blockClass.getConstructor(Vector3f.class,AssetManager.class).newInstance(pos,am);
        rootNodeQueue.add(to_add.geom);
        blockStorage.add(to_add);
        blockMap.put(pos.clone(),to_add);
    }
    public static void renderBlocks(Node rN){
        for(Geometry geom : rootNodeQueue){
            rN.attachChild(geom);
        }
    }
    public void detectBox() {
        Vector3f camPos = cam.getLocation();
        Vector3f camDir = cam.getDirection();
        Ray ray = new Ray(camPos, camDir);

        CollisionResults results = new CollisionResults();
        rootNode.collideWith(ray, results);

        if (results.size() > 0) {
            Geometry closestGeom = results.getClosestCollision().getGeometry();
            block closestBlock = null;

            // Find the block associated with this geometry
            for (block b : blockStorage) {
                if (b.geom == closestGeom) {
                    closestBlock = b;
                    break;
                }
            }

            if (closestBlock != null) {
                if (selectedBlock != null && selectedBlock != closestBlock) {
                    selectedBlock.changeClr(ColorRGBA.White); // reset old
                }
                closestBlock.changeClr(ColorRGBA.Red); // highlight new
                lastBlockPos = results.getClosestCollision().getContactPoint();
                selectedBlock = closestBlock;
            } else {
                if (selectedBlock != null){
                    selectedBlock.changeClr(ColorRGBA.White);
                    selectedBlock = null;
                }
            }

        } else {
            // Nothing hit: reset previous selected block
            if (selectedBlock != null) {
                 // hide highlight
                selectedBlock = null;
            }
        }
    }

    public static void generateChunk(int x, int y, int z,AssetManager am) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        for(int curr_z=0;curr_z<z;curr_z++){
            for(int curr_y=0;curr_y<y;curr_y++){
                for (int curr_x =0;curr_x<x;curr_x++){
                    if(curr_y < 20){
                        createBlock("textures/testTex.png", new Vector3f(curr_x,curr_y,curr_z),am,stone_block.class);
                    }else {
                        createBlock("textures/testTex.png", new Vector3f(curr_x,curr_y,curr_z),am,grass_block.class);
                    }
                    System.out.println("X: "+curr_x);
                    System.out.println("Y: "+curr_y);
                    System.out.println("Z: "+curr_z);
                    System.out.println("BLOCK CREATED");
                }
            }
        }
    }

    public static void optimizeBlocks(Node root){
        for(block b : blockStorage){
            if (b.isEnclosed(blockStorage,blockPositions)){
                root.detachChild(b.geom);
            }
        }
    }
    public void initLight(){
        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.3f,-1f,-0.2f).normalizeLocal());
        sun.setColor(ColorRGBA.White.mult(1.2f));
        rootNode.addLight(sun);
        mainLight = sun;
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.DarkGray.mult(0.5f));
        rootNode.addLight(ambient);
    }
    public void initShadows(){
        int shadowMapSize = 1024;
        DirectionalLightShadowRenderer dlsr = new DirectionalLightShadowRenderer(assetManager,shadowMapSize,3);
        dlsr.setLight(mainLight);
        dlsr.setShadowIntensity(0.5f);
        viewPort.addProcessor(dlsr);
    }
    public static void mapInputs(InputManager iM, ActionListener aL){
        iM.addMapping("LeftClick",new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        iM.addListener(aL, "LeftClick");

        iM.addMapping("RightClick",new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));
        iM.addListener(aL, "RightClick");

        iM.addMapping("ONE",new KeyTrigger(KeyInput.KEY_1));
        iM.addListener(aL,"ONE");

        iM.addMapping("TWO",new KeyTrigger(KeyInput.KEY_2));
        iM.addListener(aL,"TWO");

        iM.addMapping("THREE",new KeyTrigger(KeyInput.KEY_3));
        iM.addListener(aL,"THREE");

        iM.addMapping("FOUR",new KeyTrigger(KeyInput.KEY_4));
        iM.addListener(aL,"FOUR");
    }
    public void initUI(AssetManager aM){
        //CROSSHAIR
        int crossSize = 32;
        Picture cross = new Picture("Crosshair");
        cross.setImage(aM,"textures/cross.png",true);
        cross.setHeight(crossSize);
        cross.setWidth(crossSize);
        float x = (cam.getWidth() - crossSize) /2f;
        float y = (cam.getHeight() - crossSize) /2f;
        cross.setPosition(x,y);


        //BLOCKS
        inv_label testBlock = new inv_label(guiFont,"Test Block",25,settings.getHeight()-50,0,"test_block");
        inv_block_vals.add(testBlock);
        inv_label grassBlock = new inv_label(guiFont,"Grass Block",25,settings.getHeight()-75,0,"grass_block");
        inv_block_vals.add(grassBlock);
        inv_label stoneBlock = new inv_label(guiFont,"Stone Block",25,settings.getHeight()-100,0,"stone_block");
        inv_block_vals.add(stoneBlock);
        inv_label planksBlock = new inv_label(guiFont,"Planks Block",25,settings.getHeight()-125,0,"planks_block");
        inv_block_vals.add(planksBlock);

        guiNode.attachChild(cross);
        guiNode.attachChild(testBlock);
        guiNode.attachChild(grassBlock);
        guiNode.attachChild(stoneBlock);
        guiNode.attachChild(planksBlock);

    }
    public static void initSounds(AssetManager aM){
        breakSound = new AudioNode(aM,"audio/block_break16.wav",false);
        breakSound.setPositional(false);
        breakSound.setLooping(false);
        breakSound.setVolume(1.0f);

        placeSound = new AudioNode(aM,"audio/place_sound.wav",false);
        placeSound.setPositional(false);
        placeSound.setLooping(false);
        placeSound.setVolume(1.0f);
    }
   AssetManager aM = new AssetManager() {
       @Override
       public void addClassLoader(ClassLoader classLoader) {

       }

       @Override
       public void removeClassLoader(ClassLoader classLoader) {

       }

       @Override
       public List<ClassLoader> getClassLoaders() {
           return List.of();
       }

       @Override
       public void registerLoader(Class<? extends AssetLoader> aClass, String... strings) {

       }

       @Override
       public void unregisterLoader(Class<? extends AssetLoader> aClass) {

       }

       @Override
       public void registerLocator(String s, Class<? extends AssetLocator> aClass) {

       }

       @Override
       public void unregisterLocator(String s, Class<? extends AssetLocator> aClass) {

       }

       @Override
       public void addAssetEventListener(AssetEventListener assetEventListener) {

       }

       @Override
       public void removeAssetEventListener(AssetEventListener assetEventListener) {

       }

       @Override
       public void clearAssetEventListeners() {

       }

       @Override
       public AssetInfo locateAsset(AssetKey<?> assetKey) {
           return null;
       }

       @Override
       public <T> T loadAssetFromStream(AssetKey<T> assetKey, InputStream inputStream) {
           return null;
       }

       @Override
       public <T> T loadAsset(AssetKey<T> assetKey) {
           return null;
       }

       @Override
       public Object loadAsset(String s) {
           return null;
       }

       @Override
       public Texture loadTexture(TextureKey textureKey) {
           return null;
       }

       @Override
       public Texture loadTexture(String s) {
           return null;
       }

       @Override
       public AudioData loadAudio(AudioKey audioKey) {
           return null;
       }

       @Override
       public AudioData loadAudio(String s) {
           return null;
       }

       @Override
       public Spatial loadModel(ModelKey modelKey) {
           return null;
       }

       @Override
       public Spatial loadModel(String s) {
           return null;
       }

       @Override
       public Material loadMaterial(String s) {
           return null;
       }

       @Override
       public BitmapFont loadFont(String s) {
           return null;
       }

       @Override
       public FilterPostProcessor loadFilter(FilterKey filterKey) {
           return null;
       }

       @Override
       public FilterPostProcessor loadFilter(String s) {
           return null;
       }

       @Override
       public void setShaderGenerator(ShaderGenerator shaderGenerator) {

       }

       @Override
       public ShaderGenerator getShaderGenerator(EnumSet<Caps> enumSet) {
           return null;
       }

       @Override
       public <T> T getFromCache(AssetKey<T> assetKey) {
           return null;
       }

       @Override
       public <T> void addToCache(AssetKey<T> assetKey, T t) {

       }

       @Override
       public <T> boolean deleteFromCache(AssetKey<T> assetKey) {
           return false;
       }

       @Override
       public void clearCache() {

       }
   };
    @Override
    public void simpleInitApp() {
        viewPort.setBackgroundColor(new ColorRGBA(0.5f,0.7f,1f,1f));
        try {
            generateChunk(32,32,32,assetManager);
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        for (block b : blockStorage){
            blockPositions.add(b.getPos().clone());
        }
        buildingBlock = test_block.class;
        mapInputs(inputManager,actionListener);
        renderBlocks(rootNode);
        optimizeBlocks(rootNode);
        initSounds(assetManager);
        initLight();
        initShadows();
        flyCam.setMoveSpeed(15);
        initUI(assetManager);
    }
    @Override
    public void simpleUpdate(float tpf){
        detectBox();
    }
}