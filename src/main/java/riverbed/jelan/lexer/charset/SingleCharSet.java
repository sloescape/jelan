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
 * An immutable character set containing a single character.
 */
public class SingleCharSet extends CharSet {

    char character;
    
    public SingleCharSet(char character) {
        this.character = character;
    }
    
    public boolean contains(char character) {
        return this.character == character;
    }
    
    public String toString() {
        int i = "\t\n\r".indexOf(character);
        if (i >= 0) 
            return "SingleCharSet('\\" + "tnr".charAt(i)+ "')";
        else
            return "SingleCharSet('" + character + "')";
    }

    public void receive(CharacterVisitor visitor) {
        visitor.visit(character);
    }

}
