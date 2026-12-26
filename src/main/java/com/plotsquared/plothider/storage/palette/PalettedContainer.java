/*
 * PlotHider, an addon to hide plots for the PlotSquared plugin for Minecraft.
 * Copyright (C) IntellectualSites <https://intellectualsites.com>
 * Copyright (C) IntellectualSites team and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.plotsquared.plothider.storage.palette;

import com.plotsquared.plothider.storage.BlockStorage;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Abstract class for the implementation of a palette container storage.
 * This format is used by Minecraft to store various elements such as blocks and biome in chunk sections.
 *
 * @since 6.0.1
 */
public abstract class PalettedContainer {

    public static final int AIR = 0;

    protected final PalettedContainerType palettedContainerType;
    protected byte bitsPerEntry;
    protected final List<Integer> states;
    protected final long[] data;

    protected int size;
    protected final long maxEntryValue;

    public PalettedContainer(PalettedContainerType palettedContainerType, byte bitsPerEntry, List<Integer> states, long[] data) {
        // Yes, bitsPerEntry may be equal to 0. https://wiki.vg/Chunk_Format#Data_structure
        if ((bitsPerEntry < 0)) {
            throw new IllegalArgumentException(
                    "BitsPerEntry cannot be outside of accepted range. " + bitsPerEntry);
        }
        this.palettedContainerType = palettedContainerType;
        this.bitsPerEntry = bitsPerEntry;
        this.states = states;
        this.data = data;

        this.size = palettedContainerType.getSize();
        this.maxEntryValue = ((1L << this.bitsPerEntry) - 1);
    }

    public byte getBitsPerEntry() {
        return bitsPerEntry;
    }

    /**
     * Whether entries are indices into {@link #getStates()} rather than global ids.
     */
    public boolean hasPalette() {
        return bitsPerEntry <= palettedContainerType.getMaxPaletteBits();
    }

    public List<Integer> getStates() {
        return states;
    }

    public int getSize() {
        return size;
    }

    public abstract int get(int index);

    public abstract void set(int index, int value);

    public void write(ByteArrayOutputStream out) {
        out.write(this.bitsPerEntry);
        if (hasPalette()) {
            if (this.bitsPerEntry == 0) {
                BlockStorage.writeVarInt(out, this.states.get(0));
            } else {
                BlockStorage.writeVarInt(out, this.states.size());
                for (int state : this.states) {
                    BlockStorage.writeVarInt(out, state);
                }
            }
        }
        BlockStorage.writeLongs(out, data);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PalettedContainer that))
            return false;
        return bitsPerEntry == that.bitsPerEntry && size == that.size && maxEntryValue == that.maxEntryValue
                && palettedContainerType == that.palettedContainerType && states.equals(that.states)
                && Arrays.equals(data, that.data);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(palettedContainerType, bitsPerEntry, states, size, maxEntryValue);
        result = 31 * result + Arrays.hashCode(data);
        return result;
    }

    public static PalettedContainer build(PalettedContainerType palettedContainerType, byte bitsPerEntry, List<Integer> states, long[] data) {
        // Special case for single-valued palette.
        if (bitsPerEntry == 0)
            return new SinglePalettedContainer(palettedContainerType, bitsPerEntry, states, data);

        return new PaddedPalettedContainer(palettedContainerType, bitsPerEntry, states, data);
    }

    /**
     * Amount of longs required to store the given amount of entries. Entries never span multiple longs.
     */
    public static int getDataLength(int size, byte bitsPerEntry) {
        if (bitsPerEntry == 0) {
            return 0;
        }
        int valuesPerLong = Long.SIZE / bitsPerEntry;
        return (size + valuesPerLong - 1) / valuesPerLong;
    }
}
