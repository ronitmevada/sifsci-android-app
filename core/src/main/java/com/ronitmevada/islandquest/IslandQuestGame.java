package com.ronitmevada.islandquest;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class IslandQuestGame extends ApplicationAdapter {
    private PerspectiveCamera camera;
    private ModelBatch batch;
    private Environment environment;
    private ModelBuilder builder;
    private Model islandModel, playerModel, crystalModel, rockModel, portalModel, treeModel;
    private ModelInstance island, player, portal;
    private final Array<ModelInstance> crystals = new Array<>();
    private final Array<Vector3> crystalPositions = new Array<>();
    private final Array<ModelInstance> hazards = new Array<>();
    private final Vector3 playerPos = new Vector3(0, .85f, 5);
    private final Vector3 velocity = new Vector3();
    private final Vector3 temp = new Vector3();
    private final Vector3 portalPos = new Vector3(0, 1.4f, -12);
    private float yaw;
    private int collected;
    private boolean grounded = true, won, paused;
    private float moveX, moveZ;
    private boolean jumpRequested;
    private int movePointer = -1;
    private final ModelInstance[] trees = new ModelInstance[18];
    private SpriteBatch hud;
    private BitmapFont font;
    private com.badlogic.gdx.graphics.OrthographicCamera hudCamera;

    @Override public void create() {
        batch = new ModelBatch();
        builder = new ModelBuilder();
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, .78f, .82f, .88f, 1));
        environment.add(new DirectionalLight().set(1f, .96f, .86f, -1, -2, -1));
        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.near = .1f;
        camera.far = 120f;
        font = new BitmapFont();
        hud = new SpriteBatch();
        hudCamera = new com.badlogic.gdx.graphics.OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        buildWorld();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                float sy = Gdx.graphics.getHeight() - y;
                if (x < Gdx.graphics.getWidth() * .48f && sy < Gdx.graphics.getHeight() * .62f) {
                    movePointer = pointer;
                    updateMove(x, sy);
                } else if (x > Gdx.graphics.getWidth() * .55f && sy < Gdx.graphics.getHeight() * .62f) {
                    jumpRequested = true;
                } else if (sy > Gdx.graphics.getHeight() * .82f && x > Gdx.graphics.getWidth() - 150) {
                    paused = !paused;
                }
                return true;
            }
            @Override public boolean touchDragged(int x, int y, int pointer) {
                if (pointer == movePointer) updateMove(x, Gdx.graphics.getHeight() - y);
                return true;
            }
            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                if (pointer == movePointer) { movePointer = -1; moveX = moveZ = 0; }
                return true;
            }
            private void updateMove(int x, float y) {
                float cx = Gdx.graphics.getWidth() * .22f;
                float cy = Gdx.graphics.getHeight() * .28f;
                float dx = (x - cx) / 95f;
                float dy = (y - cy) / 95f;
                float len = (float)Math.sqrt(dx*dx + dy*dy);
                if (len > 1) { dx /= len; dy /= len; }
                moveX = dx;
                moveZ = -dy;
            }
        });
    }

    private Material material(Color color) { return new Material(ColorAttribute.createDiffuse(color)); }

    private void buildWorld() {
        long attrs = Usage.Position | Usage.Normal;
        islandModel = builder.createCylinder(34, 1.4f, 34, 32, material(new Color(.25f,.53f,.28f,1)), attrs);
        island = new ModelInstance(islandModel);
        island.transform.setToTranslation(0, -.72f, 0);
        playerModel = builder.createCapsule(.42f, 1.6f, 8, material(new Color(.16f,.4f,.95f,1)), attrs);
        player = new ModelInstance(playerModel);
        crystalModel = builder.createSphere(.72f,.95f,.72f,12,8,material(new Color(.25f,.95f,1,1)),attrs);
        rockModel = builder.createBox(1.5f,.7f,1.4f,material(new Color(.8f,.2f,.12f,1)),attrs);
        portalModel = builder.createCylinder(4.8f,.22f,4.8f,32,material(new Color(.55f,.18f,.85f,1)),attrs);
        portal = new ModelInstance(portalModel);
        portal.transform.setToTranslation(portalPos);
        treeModel = builder.createCone(1.8f,3.4f,1.8f,8,material(new Color(.08f,.35f,.2f,1)),attrs);
        float[][] crystalSpots = {{-7,2},{-4,-5},{3,-7},{8,-2},{6,6},{-9,-6},{1,8},{10,5}};
        for (float[] p : crystalSpots) {
            ModelInstance c = new ModelInstance(crystalModel);
            c.transform.setToTranslation(p[0],1.2f,p[1]);
            crystals.add(c);
            crystalPositions.add(new Vector3(p[0],1.2f,p[1]));
        }
        float[][] hazardSpots = {{-3,0},{5,1},{-8,5},{3,6},{9,-7}};
        for (float[] p : hazardSpots) {
            ModelInstance h = new ModelInstance(rockModel);
            h.transform.setToTranslation(p[0],-.02f,p[1]);
            hazards.add(h);
        }
        for (int i=0;i<trees.length;i++) {
            float a = (float)(Math.PI*2*i/trees.length);
            float r = 12 + (i%3)*2;
            ModelInstance t = new ModelInstance(treeModel);
            t.transform.setToTranslation((float)Math.cos(a)*r,1.1f,(float)Math.sin(a)*r);
            trees[i] = t;
        }
        player.transform.setToTranslation(playerPos);
    }

    @Override public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), .033f);
        if (!paused && !won) update(dt);
        Gdx.gl.glViewport(0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(.48f,.75f,.9f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        camera.position.set(playerPos.x+10,playerPos.y+9,playerPos.z+12);
        camera.lookAt(playerPos.x,playerPos.y+.4f,playerPos.z);
        camera.up.set(Vector3.Y);
        camera.update();
        batch.begin(camera);
        batch.render(island,environment);
        batch.render(portal,environment);
        batch.render(player,environment);
        for (ModelInstance t:trees) batch.render(t,environment);
        for (ModelInstance c:crystals) batch.render(c,environment);
        for (ModelInstance h:hazards) batch.render(h,environment);
        batch.end();
        drawHud();
    }

    private void update(float dt) {
        float mx = moveX, mz = moveZ;
        if (Gdx.input.isKeyPressed(Input.Keys.A)||Gdx.input.isKeyPressed(Input.Keys.LEFT)) mx -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)||Gdx.input.isKeyPressed(Input.Keys.RIGHT)) mx += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.W)||Gdx.input.isKeyPressed(Input.Keys.UP)) mz -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)||Gdx.input.isKeyPressed(Input.Keys.DOWN)) mz += 1;
        float len = (float)Math.sqrt(mx*mx + mz*mz);
        if (len > 1) { mx /= len; mz /= len; }
        if (len > .05f) {
            playerPos.x += mx * 6.2f * dt;
            playerPos.z += mz * 6.2f * dt;
            yaw = (float)Math.atan2(mx,mz);
        }
        if (grounded && (jumpRequested || Gdx.input.isKeyJustPressed(Input.Keys.SPACE))) {
            velocity.y = 8.2f;
            grounded = false;
        }
        jumpRequested = false;
        velocity.y -= 22f * dt;
        playerPos.y += velocity.y * dt;
        if (playerPos.y < .85f) { playerPos.y=.85f; velocity.y=0; grounded=true; }
        playerPos.x = MathUtils.clamp(playerPos.x,-15,15);
        playerPos.z = MathUtils.clamp(playerPos.z,-15,15);
        player.transform.setToTranslation(playerPos).rotate(Vector3.Y,yaw*MathUtils.radiansToDegrees);
        for (int i=crystals.size-1;i>=0;i--) {
            ModelInstance c = crystals.get(i);
            c.transform.rotate(Vector3.Y,90*dt);
            Vector3 p = crystalPositions.get(i);
            if (playerPos.dst(p) < 1.35f) {
                crystals.removeIndex(i);
                crystalPositions.removeIndex(i);
                collected++;
            }
        }
        for (ModelInstance h:hazards) {
            Vector3 p = h.transform.getTranslation(temp);
            if (playerPos.dst(p) < 1.35f) {
                playerPos.set(0,.85f,5);
                velocity.setZero();
                grounded=true;
            }
        }
        if (collected == 8 && playerPos.dst(portalPos) < 2.3f) won=true;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) paused=!paused;
    }

    private void drawHud() {
        hud.setProjectionMatrix(hudCamera.combined);
        hud.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.35f);
        font.draw(hud,"ISLAND QUEST",24,Gdx.graphics.getHeight()-24);
        font.getData().setScale(1f);
        font.draw(hud,"CRYSTALS  "+collected+" / 8",24,Gdx.graphics.getHeight()-54);
        font.draw(hud,collected==8?"PORTAL UNLOCKED - FIND THE RING":"COLLECT ALL 8 ENERGY CRYSTALS",24,Gdx.graphics.getHeight()-80);
        font.draw(hud,"MOVE",Gdx.graphics.getWidth()*.16f,42);
        font.draw(hud,"JUMP",Gdx.graphics.getWidth()*.83f,42);
        font.draw(hud,"Ⅱ",Gdx.graphics.getWidth()-45,Gdx.graphics.getHeight()-24);
        if (won) {
            font.getData().setScale(2.2f);
            font.draw(hud,"ISLAND CLEARED!",Gdx.graphics.getWidth()/2f-125,Gdx.graphics.getHeight()/2f);
            font.getData().setScale(1f);
            font.draw(hud,"Restart the app to play again",Gdx.graphics.getWidth()/2f-90,Gdx.graphics.getHeight()/2f-35);
        }
        if (paused) font.draw(hud,"PAUSED - tap pause or press ESC",Gdx.graphics.getWidth()/2f-130,Gdx.graphics.getHeight()/2f);
        hud.end();
    }

    @Override public void resize(int width,int height) {
        camera.viewportWidth=width;
        camera.viewportHeight=height;
        camera.update();
        hudCamera.setToOrtho(false,width,height);
    }

    @Override public void dispose() {
        batch.dispose(); hud.dispose(); font.dispose();
        islandModel.dispose(); playerModel.dispose(); crystalModel.dispose();
        rockModel.dispose(); portalModel.dispose(); treeModel.dispose();
    }
}