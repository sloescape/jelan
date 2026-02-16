/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (steve@riverbed.demon.co.uk)
 *
 *  This file is part of the Java Embedded Language Analyzer(JELAN).
 *
 *  JELAN is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as
 *  published by the Free Software Foundation, either version 3 of
 *  the License, or (at your option) any later version.
 *
 *  JELAN is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with JELAN.  If not, see <http://www.gnu.org/licenses/>.
 */
package riverbed.jelan.lexer.charset;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import riverbed.jelan.lexer.CharacterVisitor;

/**
 * A factory class for creating sparse CharSet instances. The primary motivation
 * for the use of a factory is to optimise resource consumption when employing
 * multiple character sets. Each CharSet is allocated a one-bit slice within an
 * array and Map indexed by character value.
 * 
 * This class is thread safe if not updated. The factory has no mechanism to
 * reuse resources from CharSet's that are discarded.
 */
public class CharSetFactory {

    private int arrayBoundary;
    private int nextBit = 0;
    private int[][] bits = new int[1][];

    private Map<Character, int[]>[] bitMaps = makeBitMapArray(1);

    public CharSetFactory(int arrayBoundary) {
        this.arrayBoundary = arrayBoundary;
    }

    public CharSetFactory() {
        this(128);
    }

    @SuppressWarnings("unchecked")
    private static final Map<Character, int[]>[] makeBitMapArray(int length) {
        return (Map<Character, int[]>[])new Map[length];
    }
    
    private static final Map<Character, int[]> makeBitMap() {
        return new HashMap<Character, int[]>();
    }
  
    /**
     * Create a new sparse CharSet with the given name.  The name is only used
     * to assist with debugging.
     * 
     * @param name a given name for the charset
     * @return a created CharSet instance.
     */
    public CharSet createCharSet(String name) {
        int row = nextBit / 32;
        if (row >= bits.length) {
            int[][] tempBits = bits;
            bits = new int[tempBits.length * 2][];
            System.arraycopy(tempBits, 0, bits, 0, tempBits.length);
            Map<Character, int[]>[] tempMaps = bitMaps;
            bitMaps = makeBitMapArray(tempMaps.length * 2);
            System.arraycopy(tempMaps, 0, bitMaps, 0, tempMaps.length);
        }

        if (bits[row] == null) {
            bits[row] = new int[arrayBoundary];
            bitMaps[row] = makeBitMap();
        }

        CharSet charSet = new SparseCharSet(bits[row], bitMaps[row], nextBit % 32, name);
        nextBit++;
        return charSet;
    }

    /**
     * 
     * A class representing a set of characters, providing fast set membership
     * testing.
     * 
     * TODO consider using a tailored hashmap to avoid unnecessary creation of Character
     * and int[] objects;
     * TODO Consider using a tailored hashmap for all characters (removing the need
     * for the array row. 
     */
    private static class SparseCharSet extends CharSet {

        private int[] row;
        private Map<Character, int[]> map;
        private int mask;
        private String name;

        SparseCharSet(int[] row, Map<Character, int[]> map, int bit, String name) {
            this.name = name;
            this.row = row;
            this.map = map;
            this.mask = 1 << bit;
        }

        public CharSet add(char character) {
            if (character < row.length)
                row[character] |= mask;
            else {
                Character c = Character.valueOf(character);
                int[] a = map.get(c);
                if (a == null) {
                    a = new int[1];
                    map.put(c, a);
                }
                a[0] |= mask;
            }
            return this;
        }

        public CharSet add(String chars) {
            for (int i = 0; i < chars.length(); i++)
                add(chars.charAt(i));
            return this;
        }

        private class CharSetMerger implements CharacterVisitor {

            public void visit(char character) {
                add(character);
            }

        }

        /*
         * (non-Javadoc)
         * 
         * @see lexer.CharSet#add(lexer.SparseCharSet)
         */
        public CharSet add(CharSet chars) {
            chars.receive(new CharSetMerger());
            return this;
        }

        /*
         * (non-Javadoc)
         * 
         * @see lexer.CharSet#addRange(char, char)
         */
        public CharSet addRange(char low, char high) {
            for (char c = low; c <= high; c++)
                add(c);
            return this;
        }

        /*
         * (non-Javadoc)
         * 
         * @see newlexer.CharMatch#contains(char)
         */
        /*
         * (non-Javadoc)
         * 
         * @see lexer.CharSet#contains(char)
         */
        public boolean contains(char character) {
            if (character < row.length)
                return (row[character] & mask) != 0;

            Character c = Character.valueOf(character);
            int[] a = map.get(c);
            if (a != null)
                return (a[0] & mask) != 0;

            return false;
        }

        public String toString() {
            return "SparseCharSet(" + name + ")";
        }

        public void receive(CharacterVisitor receiver) {
            for (char c = 0; c < row.length; c++) {
                if ((row[c] & mask) != 0)
                    receiver.visit(c);
            }

            Iterator<Character> i = map.keySet().iterator();
            while (i.hasNext()) {
                Character nextCharacter = i.next();
                int[] a = map.get(nextCharacter);
                if ((a[0] & mask) != 0)
                    receiver.visit(nextCharacter.charValue());
            }
        }
    }

}