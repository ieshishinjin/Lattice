package cn.kycraft.lattice.compat;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;

/**
 * 1.20.1 replacements for 1.21 {@code VertexFormat} element offsets.
 */
public final class VertexFormats {
    private VertexFormats() {}

    /**
     * Returns the byte offset of an element within the vertex format.
     *
     * <p>1.20.1's {@code VertexFormat#getOffset(int)} indexes the element list rather than taking
     * an element, and returns {@code -1} for missing elements.</p>
     *
     * @param format vertex format to query
     * @param element element to locate
     * @return byte offset, or {@code -1} when the format does not contain the element
     */
    public static int offset(VertexFormat format, VertexFormatElement element) {
        int index = format.getElements().indexOf(element);
        return index < 0 ? -1 : format.getOffset(index);
    }
}
