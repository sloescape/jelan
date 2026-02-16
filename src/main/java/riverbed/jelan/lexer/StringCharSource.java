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
 * A CharSource where the input is provided as a String.
 */
public class StringCharSource implements CharSource {
    
    private String text;
    private int index;
    private int lth;
    private boolean saving;
    private int start;

    public StringCharSource(String text) {
        this.text = text;
        this.lth = text.length();
    }
    
    public void consume() {
        index++;
    }

    public int currentLocation() {
        return index;
    }

    public int startLocation() {
        return start;
    }

    public boolean finished() {
        return index >= lth;
    }

    public char getChar() {
        return text.charAt(index);
    }

    public String getSaved() {
        if (!saving)
            throw new RuntimeException("getSaved request when tokenStream not consuming");
        return text.substring(start, index);
    }

    public boolean isSaving() {
        return saving;
    }

    public void startSaving() {
        start = index;
        saving = true;
    }

    public void stopSaving() {
        saving = false;
    }

    public boolean hasSaved() {
        return index - start > 0;
    }
    
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(StringCharSource.class.getSimpleName()).append("(");
        if (index < lth)
            sb.append("'").append(text.charAt(index)).append("'"); 
        else
            sb.append("null");
        sb.append(")");
        return sb.toString();
    }
}
