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
package riverbed.jelan.lexer;

/**
 * A factory for creating tokens.
 */
public interface TokenFactory {
    /**
     * Return a token representing the lexical item found using the current state of
     * the CharSource if necessary.  Note that many tokens are value objects and the
     * factory may not need to access the character source or create a new token 
     * instance.
     * 
     * @param cs the CharSource in which the token was found.
     * @return the constructed token
     */
    public Token makeToken(CharSource cs);
}
