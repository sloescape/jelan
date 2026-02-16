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
 * A lexer provides a service to extract a token from a stream of characters
 * represented by a CharSource.
 */
public interface Lexer {

    /**
     * Retrieve the token resulting from the most recent lexical analysis. May
     * be null while analysis is in progress.
     * 
     * @return the token discovered.
     */
    public Token currentToken();

    /**
     * Analyse and return the next token from the character source.
     * 
     * @return the Token retrieved from the character source
     */
    public Token nextToken();

    /**
     * If the given token matches the current token in the token stream 
     * retrieve the next token. If it does not match, the current token
     * remains.
     *   
     * @param token the token to be matched with the current token
     * @return true if the given token matched the current token otherwise false.
     */
    public boolean stepToken(Token token);

    /**
     * Returns true if the current token is of a specified class.
     * 
     * @return true if the current token is of a specified class otherwise false.
     */
    public boolean matchesClass(Class<? extends Token> clazz);

    /**
     * Retrieve an indication of the current source location.
     * 
     * @return the current location indicator.
     */
    public int currentLocation();

    /**
     * Set the current token discovered during lexical analysis.
     * 
     * @param token the token discovered
     */
    public void setToken(Token token);

    /**
     * Retrieve the current character source in use by the lexer.
     * 
     * @return the character source
     */
    public CharSource charSource();
    
    /**
     * Report the detection of an error in lexical analysis.
     * @param text description of the error
     */
    public void error(String text);

}