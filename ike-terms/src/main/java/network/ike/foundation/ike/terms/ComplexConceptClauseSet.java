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
 * Declares the clause model of a complex concept (IKE-Network/ike-issues#1468, row KC3): what a
 * complex concept adds that its EL++ definition cannot say, kept as one tree beside the concept's
 * stated and inferred definitions. KEC accepted the names and definitions on 2026-12-12: "Full
 * names, shown short", so each fully qualified name begins "Complex concept clause" and the
 * regular name, the one shown, is the short one.
 *
 * <p><b>What a vertex means</b> is an expression language construct the set already has, so the
 * model adds none of its own: Presence AND, OR and NOT for the connectives; Equal to, Greater
 * than, Greater than or equal to, Less than and Less than or equal to for the comparisons;
 * Existence; Concept set membership; Property access; Measure count and Measure sum; Measure
 * within and Measure overlaps; Statement retrieval for a retrieve; Member of reference set for a
 * value set; and Boolean literal, Integer literal, Float literal, Quantity literal and Code
 * literal for what is written into an expression. The model adds the root vertex, the pattern
 * with its purpose and its field, and the six keys of what a vertex says.
 *
 * <p>These terms take the place of the ones Komet's complex clause plugin wrote into each
 * knowledge base at start: the plugin reads the starter set's, and writes none of its own.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and the pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class ComplexConceptClauseSet {

    /** Birth FQN of the clause model root. */
    static final String ROOT_FQN = "Complex concept clause model (IkeFoundation)";

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private ComplexConceptClauseSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        set.concept(ROOT_FQN).at(inception)
                .synonym("Clause model")
                .definition("A clause of a complex concept as one tree: the pattern whose field is the"
                        + " tree, the meaning of each vertex, and the keys of the properties a vertex"
                        + " has.")
                .isA(IKE_BASE_MODEL_CONCEPT);

        // ── The clause, and the pattern ──────────────────────────────────────
        named(set, inception, "Complex concept clause", "Complex concept clause", ROOT_FQN,
                "What a complex concept adds that its EL++ definition cannot say, as one expression"
                        + " that can be evaluated. The root vertex of the clause's tree, and the meaning"
                        + " of the pattern.");
        named(set, inception, "Complex concept clause structure", "Clause structure", ROOT_FQN,
                "The purpose of the pattern: to keep a clause as one tree.");
        named(set, inception, "Complex concept clause tree", "Clause tree", ROOT_FQN,
                "The tree that is the clause: the one field of the pattern.");

        ConceptFacade structure = set.conceptRef(fqn("Complex concept clause structure"));
        set.pattern(fqn("Complex concept clause pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Complex concept clause")))
                .purpose(structure)
                .field(set.conceptRef(fqn("Complex concept clause tree")), structure, KernelConcept.DITREE_FIELD)
                .synonym("Complex concept clause pattern")
                .definition("One clause of a complex concept, as one tree. The component it refers to"
                        + " is the complex concept. It sits beside the concept's stated and inferred"
                        + " definitions.");

        // ── The keys of what a vertex says ───────────────────────────────────
        named(set, inception, "Complex concept clause property", "Clause property", ROOT_FQN,
                "The key of a property a vertex of a clause has.");
        named(set, inception, "Complex concept clause operand value", "Clause operand value", fqn("Complex concept clause property"),
                "The key of a literal's value: a number or a truth value.");
        named(set, inception, "Complex concept clause operand unit", "Clause operand unit", fqn("Complex concept clause property"),
                "The key of the unit of a quantity, written in UCUM.");
        named(set, inception, "Complex concept clause operand concept", "Clause operand concept", fqn("Complex concept clause property"),
                "The key of the concept a vertex names: the class a retrieve or a set is of, or the"
                        + " code of a code literal.");
        named(set, inception, "Complex concept clause path or alias", "Clause path or alias", fqn("Complex concept clause property"),
                "The key of the name of the part that a property access reads, or of the alias a"
                        + " retrieve is known by.");
        named(set, inception, "Complex concept clause source label", "Clause source label", fqn("Complex concept clause property"),
                "The key of the name of the source a property is read from, such as a definition of a"
                        + " CQL library.");
        named(set, inception, "Complex concept clause resource type", "Clause resource type", fqn("Complex concept clause property"),
                "The key of the kind of record a retrieve asks for.");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    /** A concept whose regular name, the one shown, may be shorter than its fully qualified name. */
    private static void named(KnowledgeSet set, ActiveStamp stamp, String name, String shownAs, String parentFqn,
                              String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(shownAs)
                .definition(definition)
                .isA(set.conceptRef(parentFqn));
    }
}
