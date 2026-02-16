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
 * A rule to mark a child rule as optional.
 */
public class OptRule extends AbstractRule {

    private Rule rule;

    public OptRule(Rule rule) {
        super("optional");
        this.rule = rule;
    }

    public OptRule(String name, Rule rule) {
        super(name);
        this.rule = rule;
    }

    public Match matches(Parser parser) {
        Match match = matchRule(parser, rule);
        if (match == Match.UNMATCHED)
            match = Match.EMPTY;
        return match;
    }

    public Match require(Parser parser) {
        return matchRule(parser, rule);
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitOptRule(this);
    }

    public Rule getChildRule() {
        return rule;
    }

}
