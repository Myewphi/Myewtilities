package dev.myewphi.props;

import com.hypixel.hytale.builtin.hytalegenerator.bounds.Bounds3i;
import com.hypixel.hytale.builtin.hytalegenerator.props.Prop;
import com.hypixel.hytale.builtin.hytalegenerator.rng.RngField;
import com.hypixel.hytale.math.util.FastRandom;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScrambledQueueProp extends Prop {
    @Nonnull
    private final List<Prop> props;
    @Nonnull
    private final Bounds3i readBounds_voxelGrid;
    @Nonnull
    private final Bounds3i writeBounds_voxelGrid;
    @Nonnull
    private final RngField rngField;
    @Nonnull
    private final FastRandom random;

    public ScrambledQueueProp(@Nonnull List<Prop> propChain, int seed) {
        this.rngField = new RngField(seed);
        this.random = new FastRandom();

        if (propChain.isEmpty()) {
            this.props = List.of();
            this.readBounds_voxelGrid = new Bounds3i();
            this.writeBounds_voxelGrid = new Bounds3i();
        } else {
            this.props = new ArrayList<>(propChain);
            this.readBounds_voxelGrid = new Bounds3i();
            this.writeBounds_voxelGrid = new Bounds3i();

            for (Prop prop : propChain) {
                this.readBounds_voxelGrid.encompass(prop.getReadBounds_voxelGrid());
                this.writeBounds_voxelGrid.encompass(prop.getWriteBounds_voxelGrid());
            }
        }
    }

    @Override
    public boolean generate(@Nonnull Prop.Context context) {

        int localSeed = this.rngField.get(context.position.x, context.position.y, context.position.z);
        this.random.setSeed(localSeed);

        List<Prop> scrambledProps = new ArrayList<>(List.of());
        for(Prop prop : this.props){
            scrambledProps.add(random.nextInt(scrambledProps.size() + 1), prop);
        }

        for (Prop prop : scrambledProps) {
            boolean hasGenerated = prop.generate(context);
            if (hasGenerated) {
                return true;
            }
        }

        return false;
    }

    @Nonnull
    @Override
    public Bounds3i getReadBounds_voxelGrid() {
        return this.readBounds_voxelGrid;
    }

    @Nonnull
    @Override
    public Bounds3i getWriteBounds_voxelGrid() {
        return this.writeBounds_voxelGrid;
    }
}
