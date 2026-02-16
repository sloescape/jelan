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
 * A CharSource provides a simple input source of characters. It is designed to
 * support a single pass left to right lexical analysis of a character stream.
 * As a convenience to lexical analyzers, it makes all the characters that have been
 * consumed from the CharSource since a selected save point available as a string.
 */
public interface CharSource {

    /**
     * Returns the current character of the CharSource. An exception will be
     * thrown if the end of the CharSource has been reached, indicated by
     * finished() returning true.
     **/
    public char getChar();

    /**
     * Consumes the current character from the CharSource and steps to the next
     * character . After calling consume, finished() should be invoked before
     * attempting a getChar.
     **/
    public void consume();

    /** Returns true when there are no more characters available */
    public boolean finished();

    /**
     * Returns a String of all the characters that have been consumed from the
     * CharSource. This excludes the current character (that is, the character
     * that would be returned by calling get).
     **/
    public String getSaved();

    /**
     * restarts the collection of consumed characters from the CharSource with
     * the current character.
     **/
    public void stopSaving();

    /**
     * Starts the collection of consumed characters from the CharSource with the
     * current character.
     **/
    public void startSaving();

    /**
     * Returns true if consumed characters are currently being collected
     */
    public boolean isSaving();

    /**
     * Returns an integer indicating the location of the current character within
     * the CharSource. It's structure is opaque but it can be used to detect
     * whether any characters have been consumed since an earlier invocation.
     */
    public int currentLocation();

    /**
     * Indicates whether there are any currently saved characters
     * @return true if there are saved characters
     */
    public boolean hasSaved();

    /**
     * Returns an indication of the location where character saving was started. If not saving, currentLocation is returned. 
     */
    public int startLocation();
}