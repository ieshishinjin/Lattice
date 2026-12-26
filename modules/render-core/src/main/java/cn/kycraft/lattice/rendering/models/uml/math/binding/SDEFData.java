package cn.kycraft.lattice.rendering.models.uml.math.binding;

import org.joml.Vector3f;

import java.util.Objects;

public record SDEFData(Vector3f c, Vector3f r0, Vector3f r1) {
    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (!(obj instanceof SDEFData other)) return false;
        return c.equals(other.c) && r0.equals(other.r0) && r1.equals(other.r1);
    }

    @Override
    public int hashCode() {
        return Objects.hash(c, r0, r1);
    }
}
