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
package riverbed.jelan.parser.softparser;

import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;

/**
 * Call a ParseHandler type client handler to signal the start and end of evaluation
 * of a rule subgraph and indicate whether the subgraph was matched. 
 */

public class CallRule extends AbstractRule {

    private Rule rule;
    private Object marker;
    
    public CallRule(Object marker, Rule rule) {
        super("call " + marker);
        this.marker = marker;
        this.rule = rule;
    }
    
    public Match matches(Parser parser) {
        ParseHandler handler = (ParseHandler)parser.getHandler();
        handler.startCall(marker);
        Match matches = rule.matches(parser);
        handler.endCall(marker, matches == Match.MATCHED);
        return matches;
    }

    public Match require(Parser parser) {
        ParseHandler handler = (ParseHandler)parser.getHandler();
        handler.startCall(marker);
        Match match = requireRule(parser, rule);
        handler.endCall(marker, match == Match.MATCHED);
        return match;
    }
    
    public String toString() {
        return "call(" + rule + ")";
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitCallRule(this);
    }

    public Rule getChildRule() {
        return rule;
    }

    public Object getMarker() {
        return marker;
    }
}
