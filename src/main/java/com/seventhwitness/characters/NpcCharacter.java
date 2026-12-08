package com.seventhwitness.characters;

import com.jme3.asset.AssetManager;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

/**
 * Wraps a 3D NPC character spatial with subtle breathing and head-turn idle animation.
 */
public class NpcCharacter {
    private final CharacterId id;
    private final Node node;
    private final Spatial torsoPivot;
    private final Spatial headPivot;
    private final float baseTorsoY;
    private float time = 0f;

    public NpcCharacter(AssetManager am, CharacterId id, Vector3f position, float yawRadians) {
        this.id = id;
        this.node = CharacterModelFactory.createCharacterMesh(am, id);
        this.node.setLocalTranslation(position);
        this.node.setLocalRotation(new Quaternion().fromAngleAxis(yawRadians, Vector3f.UNIT_Y));
        this.torsoPivot = this.node.getChild("TorsoPivot");
        this.headPivot = this.node.getChild("HeadPivot");
        this.baseTorsoY = torsoPivot != null ? torsoPivot.getLocalTranslation().y : 0.82f;
        this.time = Math.abs(id.ordinal() * 1.7f);
    }

    public CharacterId getId() {
        return id;
    }

    public Node getNode() {
        return node;
    }

    public void update(float tpf) {
        time += tpf;
        if (torsoPivot != null) {
            float breath = FastMath.sin(time * 1.8f) * 0.012f;
            torsoPivot.setLocalTranslation(0f, baseTorsoY + breath, 0f);
        }
        if (headPivot != null) {
            float turn = FastMath.sin(time * 0.75f) * 0.12f;
            float nod = FastMath.sin(time * 1.1f) * 0.03f;
            headPivot.setLocalRotation(new Quaternion().fromAngles(nod, turn, 0f));
        }
    }
}
