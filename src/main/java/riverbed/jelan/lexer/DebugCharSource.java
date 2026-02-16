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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A decorator class that supports debug logging for a CharSource. A decorator 
 * has been used in place of direct logging in CharSource implementations to 
 * avoid impacting the perfomance of the low level character retrieval operations
 * when debug is not required.
 */
public class DebugCharSource implements CharSource {
    /** Destination for all log output */
    private static final Logger log = LoggerFactory.getLogger(DebugCharSource.class);
    
    private CharSource charSource;
    
    public DebugCharSource(CharSource charSource) {
        this.charSource = charSource;
        if (log.isDebugEnabled()) {
            if (charSource.finished())
                log.debug("scan end"); 
            else
                log.debug("next char is '" + charSource.getChar() + "'");
        }
    }

    public void consume() {
        charSource.consume();
        if (log.isDebugEnabled()) {
            if (charSource.finished())
                log.debug("scan end"); 
            else
                log.debug("next char is '" + charSource.getChar() + "'");
        }
    }

    public int currentLocation() {
        return charSource.currentLocation();
    }

    public int startLocation() {
        return charSource.startLocation();
    }

    public boolean finished() {
        return charSource.finished();
    }

    public char getChar() {
        return charSource.getChar();
    }

    public String getSaved() {
        return charSource.getSaved();
    }

    public boolean hasSaved() {
        return charSource.hasSaved();
    }

    public boolean isSaving() {
        return charSource.isSaving();
    }

    public void startSaving() {
        charSource.startSaving();
    }

    public void stopSaving() {
        charSource.stopSaving();
    } 
}
