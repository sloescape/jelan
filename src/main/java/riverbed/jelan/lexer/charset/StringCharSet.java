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
 * An immutable character set where the characters in the set are defined by the
 * contents of a string. 
 */
public class StringCharSet extends CharSet {

    private String chars;
    
    /**
     * Construct a new StringCharSet whose member characters are defined by the
     * given string.  
     * @param chars
     */
    public StringCharSet(String chars) {
        this.chars = chars;
    }
    
    public boolean contains(char character) {
        return chars.indexOf(character) >= 0;
    }
    
    public String toString() {
        return "StringCharSet('" + chars + "')";
    }

    public void receive(CharacterVisitor visitor) {
        for (int i=chars.length()-1;i >= 0; i--)
            visitor.visit(chars.charAt(i));
    }

}
