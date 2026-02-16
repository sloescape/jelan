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

import riverbed.jelan.lexer.CharacterVisitor;

/**
 * Abstract representation of a character set.  Supports membership testing and
 * the facility to visit all members of the set.  Also includes optional methods
 * for adding characterst to the set after construction.  
 */
public abstract class CharSet {

    /**
     * Add a single character to the set.  Optional method.
     * @param character the character to be added
     * @return the updated char set
     */
    public CharSet add(char character) {
        throw new UnsupportedOperationException("Cannot add to this CharSet");
    }

    /**
     * Add multiple characters to the set from a string.  Optional method.
     * @param chars string containing the characters to be added
     * @return the updated char set
     */
    public CharSet add(String chars) {
        throw new UnsupportedOperationException("Cannot add to this CharSet");
    }

    /**
     * Add characters from an existing charset to this set.  Optional method.
     * @param chars CharSet containing the characters to be added
     * @return the updated char set
     */
    public CharSet add(CharSet chars) {
        throw new UnsupportedOperationException("Cannot add to this CharSet");
    }

    /**
     * Add a range of characters to the set.  Optional method.
     * @param low the lowest character in the range to be added
     * @param high the highest character in the range to be added
     * @return the updated char set.
     */
    public CharSet addRange(char low, char high) {
        throw new UnsupportedOperationException("Cannot add to this CharSet");
    }

    /**
     * Test whether a specific character is a member of the character set. 
     * @param character the character to be tested
     * @return true if the given character is a member otherwise false
     */
    public abstract boolean contains(char character);

    /**
     * Traverse the character set, invoking the visit method on the
     * CharacterVisitor for every character that is a member of the set.  
     * @param visitor CharacterVisitor supprting the visit method for invocation
     */
    public abstract void receive(CharacterVisitor visitor);
}