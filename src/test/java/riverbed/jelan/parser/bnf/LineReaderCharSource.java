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

package riverbed.jelan.parser.bnf;

import java.io.IOException;
import java.io.LineNumberReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import riverbed.jelan.lexer.CharSource;

public class LineReaderCharSource implements CharSource {
    
    private static final Logger log = LoggerFactory.getLogger(LineReaderCharSource.class);

    private LineNumberReader in;
    
    private String text;
    private int index;
    private int lth;
    
    // TODO optimise by only using saveBuffer when saved spans charBuffers
    private StringBuilder saveBuffer = new StringBuilder();

    private boolean saving;

    public LineReaderCharSource(LineNumberReader in) {
        this.in = in;
    }
    
    public void consume() {
        if (saving)
            if (index == lth)
                saveBuffer.append('\n');
            else
                saveBuffer.append(text.charAt(index));
        index++;
    }

    public int currentLocation() {
        return in.getLineNumber()*1000+index;
    }

    public int startLocation() {
        return in.getLineNumber()*1000+index-saveBuffer.length();
    }


    private void fillBuffer() {
        index = 0;
        try {
            text = in.readLine();
            lth = text == null ? -1 : text.length();
            if (log.isDebugEnabled()) {
                log.debug(lth + ", " + text);
            }
        } catch (IOException e) {
            throw new RuntimeException("file read failure", e);
        }
    }
    
    public boolean finished() {
        if (index <= lth)
            return false;
        fillBuffer();
        return lth == -1;
    }

    public char getChar() {
        if (index >= lth) {
            if (index == lth)
                return '\n';
            else {
                fillBuffer();
                if (lth == -1)
                    throw new RuntimeException("getChar after input finished");
            }
        }
        
        char c = text.charAt(index);
        return c;
    }

    public String getSaved() {
        if (!saving)
            throw new RuntimeException("getSaved request when tokenStream not consuming");
        return saveBuffer.toString();
    }

    public boolean hasSaved() {
        return saveBuffer.length() > 0;
    }

    public boolean isSaving() {
        return saving;
    }

    public void startSaving() {
        saveBuffer.setLength(0);
        saving = true;
    }

    public void stopSaving() {
        saving = false;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(LineReaderCharSource.class.getSimpleName()).append("(");
        if (index < lth)
            sb.append("'").append(text.charAt(index)).append("'"); 
        if (index == lth)
            sb.append("newline"); 
        else
            sb.append("null");
        sb.append(")");
        return sb.toString();
    }

}
