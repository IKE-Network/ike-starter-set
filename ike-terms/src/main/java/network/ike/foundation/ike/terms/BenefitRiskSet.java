/*
 * Copyright © 2026 IKE Network (support@ike.network)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package network.ike.foundation.ike.terms;

import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.EntityProxy;
import dev.ikm.tinkar.terms.KernelConcept;

/**
 * Declares the two models of a benefit-risk assessment (IKE-Network/ike-issues#1468, rows BP2, BR1
 * and BR2; ike-lab-documents topic {@code dev-benefit-risk-blocks}): the value tree, which says
 * what is weighed, and the effects table, which records what was found for each alternative. KEC,
 * 2026-12-12: "In this batch", "Today's form, now", and each draft "Accept as drafted".
 *
 * <p><b>Today's form.</b> Each model is one tree in one semantic, as a decision tree is: a
 * pattern with one field, the tree, and three concepts, its meaning, its purpose and its field.
 * A vertex means one of the node concepts here, and the keys are what is said of it.
 *
 * <p><b>The value tree</b> is about the goal concept at its root. A domain says whether its
 * effects count for an alternative or against it, a criterion says which direction is better, and
 * a gate names the result it passes on, written as a word until the points of a scale are terms.
 *
 * <p><b>The effects table</b> is about the document block that states it, and names its value
 * tree by a key on its root. An arm cites the filed findings it rests on, by reference, or states
 * a result in a word; a number is an ANF statement, so an arm has no keys for numbers, and the
 * source of an arm is the decision tree's Basis source key. The effect, and which alternative it
 * favors, are computed and never stored.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}. {@code Criterion node} keeps clear of
 * {@code Criterion}, which the set has with another meaning: a test applied to one statement.
 */
final class BenefitRiskSet {

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private BenefitRiskSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        // ── The value tree ───────────────────────────────────────────────────
        set.concept(fqn("Value tree model")).at(inception)
                .synonym("Value tree model")
                .definition("The pattern for a value tree, the kinds of its parts, and the keys of what"
                        + " is said of a part.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        concept(set, inception, "Value tree node", "Value tree model",
                "A part of a value tree: a goal, a domain, a criterion or a gate.");
        concept(set, inception, "Goal node", "Value tree node",
                "The root of a value tree: what the assessment is to decide.");
        concept(set, inception, "Domain node", "Value tree node",
                "A branch of a value tree that groups the criteria of one polarity.");
        concept(set, inception, "Criterion node", "Value tree node",
                "A leaf of a value tree on which the alternatives are compared and traded against the"
                        + " other criteria. It says which direction is better.");
        concept(set, inception, "Gate node", "Value tree node",
                "A leaf of a value tree whose result is not traded: an alternative that does not pass"
                        + " it is left out of the weighing. It names the result it passes on.");
        concept(set, inception, "Value tree property", "Value tree model",
                "A key of what is said of a part of a value tree.");
        concept(set, inception, "Polarity", "Value tree property",
                "Whether the effects of a domain count for an alternative or against it: a polarity"
                        + " kind.");
        concept(set, inception, "Better direction", "Value tree property",
                "Which way a criterion's result is better: a direction kind.");
        concept(set, inception, "Passing result", "Value tree property",
                "The result a gate passes on. It is written as a word until the points of a scale are"
                        + " terms.");
        concept(set, inception, "Polarity kind", "Value tree model",
                "The value of the Polarity key: favorable or unfavorable.");
        named(set, inception, "Favorable polarity", "Favorable", "Polarity kind",
                "The effects of the domain count for an alternative.");
        named(set, inception, "Unfavorable polarity", "Unfavorable", "Polarity kind",
                "The effects of the domain count against an alternative.");
        concept(set, inception, "Direction kind", "Value tree model",
                "The value of the Better direction key: higher or lower.");
        named(set, inception, "Higher is better", "Higher", "Direction kind",
                "A higher result of the criterion is the better one.");
        named(set, inception, "Lower is better", "Lower", "Direction kind",
                "A lower result of the criterion is the better one.");

        concept(set, inception, "Value tree", "Value tree model",
                "What a benefit-risk assessment weighs, as one tree: its root is the goal, its branches"
                        + " are the domains of favorable and of unfavorable effects, and its leaves are"
                        + " the criteria the alternatives are compared on and the gates they must pass."
                        + " It is written before the evidence is read. The meaning of the value tree"
                        + " pattern.");
        concept(set, inception, "Value tree structure", "Value tree model",
                "Carrying a value tree as a tree: the purpose of the value tree pattern and its field.");
        concept(set, inception, "Value tree content", "Value tree model",
                "The tree that is the value tree: the field of the value tree pattern.");
        ConceptFacade valueTreeStructure = set.conceptRef(fqn("Value tree structure"));
        set.pattern(fqn("Value tree pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Value tree")))
                .purpose(valueTreeStructure)
                .field(set.conceptRef(fqn("Value tree content")), valueTreeStructure, KernelConcept.DITREE_FIELD)
                .synonym("Value tree pattern")
                .definition("One value tree, as one tree about the goal concept at its root: its"
                        + " vertices are the goal, the domains, the criteria and the gates, and their"
                        + " identities persist across versions.");

        // ── The effects table ────────────────────────────────────────────────
        set.concept(fqn("Effects model")).at(inception)
                .synonym("Effects model")
                .definition("The pattern for an effects table, the kinds of its parts, and the keys of"
                        + " what is said of a part.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        concept(set, inception, "Effects table node", "Effects model",
                "A part of an effects table: an alternative, a row or an arm.");
        concept(set, inception, "Compared alternative", "Effects table node",
                "One of the two alternatives an effects table compares. The first is the one a positive"
                        + " effect favors.");
        concept(set, inception, "Effects row", "Effects table node",
                "The row of an effects table for one leaf of the value tree, a criterion or a gate,"
                        + " which it names by the leaf's concept.");
        concept(set, inception, "Arm summary", "Effects table node",
                "What an effects table says of one alternative on one row: the findings it cites, or a"
                        + " result.");
        concept(set, inception, "Effects table property", "Effects model",
                "A key of what is said of a part of an effects table.");
        concept(set, inception, "Value tree reference", "Effects table property",
                "The value tree whose leaves the rows of the table name, by reference.");
        concept(set, inception, "Cited findings", "Effects table property",
                "The filed findings an arm rests on, by reference, never as copies.");
        concept(set, inception, "Stated result", "Effects table property",
                "A result an arm states in a word, such as not applicable.");

        concept(set, inception, "Effects table", "Effects model",
                "The record of a benefit-risk assessment, as one tree: its root names the value tree it"
                        + " reads, and beneath it are the two alternatives compared and one row for each"
                        + " leaf of the value tree, with an arm for each alternative. An arm cites the"
                        + " findings it rests on or states a result. The effect, and which alternative"
                        + " it favors, are computed and never stored. The meaning of the effects table"
                        + " pattern.");
        concept(set, inception, "Effects table structure", "Effects model",
                "Carrying an effects table as a tree: the purpose of the effects table pattern and its"
                        + " field.");
        concept(set, inception, "Effects table content", "Effects model",
                "The tree that is the effects table: the field of the effects table pattern.");
        ConceptFacade effectsTableStructure = set.conceptRef(fqn("Effects table structure"));
        set.pattern(fqn("Effects table pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Effects table")))
                .purpose(effectsTableStructure)
                .field(set.conceptRef(fqn("Effects table content")), effectsTableStructure, KernelConcept.DITREE_FIELD)
                .synonym("Effects table pattern")
                .definition("One effects table, as one tree about the document block that states it:"
                        + " its root names the value tree it reads, and its vertices are the two"
                        + " alternatives compared, the rows and their arms.");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parent, String definition) {
        named(set, stamp, name, name, parent, definition);
    }

    /** A concept whose regular name, the one shown, is shorter than its fully qualified name. */
    private static void named(KnowledgeSet set, ActiveStamp stamp, String name, String shownAs, String parent,
                              String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(shownAs)
                .definition(definition)
                .isA(set.conceptRef(fqn(parent)));
    }
}
