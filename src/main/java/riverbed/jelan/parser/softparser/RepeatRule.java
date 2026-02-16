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
 * A parse rule that repeatedly matches a child rule until it stops matching.   
 */
public class RepeatRule extends AbstractRule {

    private Rule rule;
    private int repeatCount;

    public RepeatRule(Rule rule) {
        this("repeat", rule, 0);
    }

    public RepeatRule(String name, Rule rule) {
        this(name, rule, 0);
    }

    public RepeatRule(Rule rule, int repeatCount) {
        this("repeat", rule, repeatCount);
    }

    public RepeatRule(String name, Rule rule, int repeatCount) {
        super(name);
        this.rule = rule;
        this.repeatCount = repeatCount;
    }

    public Match matches(Parser parser) {
        int i = 0;
        Match match = matchRule(parser, rule);
        while (match == Match.MATCHED) {
            i++;
            match = matchRule(parser, rule);
        }
            
        if (match != Match.FAILED) {
            if (i == 0 && repeatCount == 0)
                match = Match.EMPTY;
            else
                match = i >= repeatCount ? Match.MATCHED : Match.UNMATCHED;
        }
        return match;
    }

    public Match require(Parser parser) {
        Match match = Match.MATCHED;
        int i=0;
        while (i < repeatCount) {
            match = requireRule(parser, rule);
            if (match != Match.MATCHED)
                break;
            i++;
        }
        
        while (match == Match.MATCHED) {
            match = matchRule(parser, rule);
        }
        
        return match;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitRepeatRule(this);
    }

    public Rule getChildRule() {
        return rule;
    }

    public int getRepeatCount() {
        return repeatCount;
    }

}
