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
 * Represents a token found by the lexical analyser.
 */
public interface Token {

    /** a pseudo-token indicating that the end of the input has been reached. */
    public static final Token END_TOKEN = new Token() {
        public boolean matches(Token token) {
            return this == token;
        }

        public String toString() {
            return "<end>";
        }

        public String getText() {
            return "";
        }
    };

    public static final Token START_TOKEN = new Token() {
        public boolean matches(Token token) {
            return this == token;
        }

        public String toString() {
            return "<start>";
        }

        public String getText() {
            return "";
        }
    };

    /**
     * Returns true if this token considers itself to match the given token.
     * Matching is not necessarily the same as equality and it is possible for
     * two tokens to match but not be equal.
     * 
     * @param token
     *            the token to be compared
     * @return true if the token matches otherwise false.
     */
    public boolean matches(Token token);

    /**
     * Retrieves the text associated with the token
     * 
     * @return the token text
     */
    public String getText();
}