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
 * Declares a decision method and the record of applying one (IKE-Network/ike-issues#1468, rows
 * DM1, DM2 and DM3; ike-lab-documents topic {@code dev-decision-method-blocks}, "Settled by KEC
 * 2026-09-30, each as proposed", and asked again on 2026-12-12: "Stand, in this batch").
 *
 * <p><b>Two chronologies, never one.</b> A method is its steward's work: named inputs, ordered
 * criteria, and the outcomes a criterion can yield. A record is one application of one version
 * of a method to one case. A record names the method and the STAMP of the version applied and
 * never copies the method's text, so a later change to the method cannot change what a past
 * review decided.
 *
 * <p><b>Seven patterns.</b> Three state a method: the method, an input kind, and a criterion.
 * Four keep a record: the record, a bound input, a criterion outcome, and the decision, which is
 * kept apart from the outcomes so that a reviewer can decide against the criteria and say why.
 * The fields are the ones the topic lists. What the topic gives as text and is a sentence, a
 * purpose, a criterion's statement and a rationale, is a reference to an ANF statement, by
 * KEC's rule of 2026-12-12: "I think we always do an ANF statement", with the ANF narrative
 * statement as the fallback. A title and a prompt are labels and stay text.
 *
 * <p><b>Three outcomes,</b> as concepts: met, not met, and not determinable. Not determinable
 * is what is written when a bound input is missing or an expression cannot be evaluated. The
 * gates of a value tree use the same three.
 *
 * <p><b>Names.</b> The set has an {@code Input kind} and a {@code Criterion} already, and both
 * are other things: a key of a decision tree, and a test on one statement in the expression
 * language. So the method's are {@code Method input kind} and {@code Method criterion}.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class DecisionMethodSet {

    /** Birth FQN of the decision method model root. */
    static final String ROOT_FQN = "Decision method model (IkeFoundation)";

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private DecisionMethodSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        set.concept(ROOT_FQN).at(inception)
                .synonym("Decision method model")
                .definition("The patterns of a decision method and of the record of applying one to a"
                        + " case, what each pattern and each field means, and the three outcomes of a"
                        + " criterion.")
                .isA(IKE_BASE_MODEL_CONCEPT);

        // ── What the seven patterns mean, and why they exist ─────────────────
        concept(set, inception, "Decision method", ROOT_FQN,
                "A method for reaching one decision, stated so that it can be applied to a case: its"
                        + " named inputs, its criteria in order, and the outcomes a criterion can yield."
                        + " It is its steward's work, and a change to it is a new version. The meaning"
                        + " of the decision method pattern.");
        concept(set, inception, "Method input kind", ROOT_FQN,
                "A named input of a decision method: the concept a bound input must be an instance or a"
                        + " member of, whether the input is required, and the prompt shown for it. The"
                        + " meaning of the method input kind pattern. Input kind, without the first"
                        + " word, is another thing: a key of a decision tree.");
        concept(set, inception, "Method criterion", ROOT_FQN,
                "One criterion of a decision method: what it tests, as a statement and as an expression"
                        + " that can be evaluated over the method's input kinds. The meaning of the"
                        + " method criterion pattern. Criterion, without the first word, is another"
                        + " thing: a test on one statement in the expression language.");
        concept(set, inception, "Decision record", ROOT_FQN,
                "One application of one version of a decision method to one case: the inputs bound,"
                        + " what each criterion came to, and the decision. It names the method and the"
                        + " version applied and never copies the method, so a later change to the method"
                        + " cannot change what a past review decided. The meaning of the decision record"
                        + " pattern.");
        concept(set, inception, "Bound input", ROOT_FQN,
                "One input kind of a method bound to a component of the case, by reference. The meaning"
                        + " of the bound input pattern.");
        concept(set, inception, "Criterion outcome", ROOT_FQN,
                "What one criterion came to in one decision record: one of the three outcomes, the"
                        + " rationale, and the sources the rationale cites. An override by the reviewer"
                        + " is a new version, and the evaluated outcome stays in history. The meaning of"
                        + " the criterion outcome pattern.");
        concept(set, inception, "Recorded decision", ROOT_FQN,
                "The reviewer's decision in one decision record, with its rationale. It is kept apart"
                        + " from the criterion outcomes so that a reviewer can decide against the"
                        + " criteria and say why. The meaning of the recorded decision pattern.");
        concept(set, inception, "Decision method definition", ROOT_FQN,
                "Stating a decision method so that it can be applied to a case and its criteria"
                        + " evaluated: the purpose of the three method patterns and their fields.");
        concept(set, inception, "Decision record keeping", ROOT_FQN,
                "Keeping what was bound, what each criterion came to and what was decided when a method"
                        + " was applied to a case: the purpose of the four record patterns and their"
                        + " fields.");

        // ── The three outcomes of a criterion ────────────────────────────────
        concept(set, inception, "Criterion outcome kind", ROOT_FQN,
                "The value of a criterion's outcome: met, not met, or not determinable. A gate of a"
                        + " value tree comes to one of the same three.");
        named(set, inception, "Criterion met", "Met", fqn("Criterion outcome kind"),
                "The criterion was evaluated and is satisfied.");
        named(set, inception, "Criterion not met", "Not met", fqn("Criterion outcome kind"),
                "The criterion was evaluated and is not satisfied.");
        named(set, inception, "Criterion not determinable", "Not determinable", fqn("Criterion outcome kind"),
                "The criterion could not be evaluated: a bound input is missing, or its expression"
                        + " cannot be evaluated. It is what is written in place of a guess.");

        // ── The fields ───────────────────────────────────────────────────────
        concept(set, inception, "Decision method field", ROOT_FQN,
                "What a field of one of the decision method patterns or decision record patterns"
                        + " means.");
        field(set, inception, "Method title",
                "The title a decision method is known by.");
        field(set, inception, "Method purpose",
                "Why the method exists. It is an ANF statement, by reference: a narrative statement"
                        + " where nothing better can be written.");
        field(set, inception, "Informed decision",
                "The decision the method's criteria inform: a concept.");
        field(set, inception, "Method criteria",
                "The criteria of the method, in the order they are applied, by reference.");
        field(set, inception, "Method input kinds",
                "The input kinds of the method, in the order they are asked for, by reference.");
        field(set, inception, "Method outcomes",
                "The concept whose members are the outcomes a criterion of the method can yield.");
        field(set, inception, "Input class",
                "The concept a bound input must be an instance or a member of.");
        field(set, inception, "Input required",
                "Whether the method cannot be applied until this input is bound.");
        field(set, inception, "Input prompt",
                "The words a block shows when it asks for this input.");
        field(set, inception, "Criterion statement",
                "What the criterion tests, as stated. It is an ANF statement, by reference: a narrative"
                        + " statement where nothing better can be written.");
        field(set, inception, "Criterion logic",
                "The expression that evaluates the criterion, by reference: a CQL library, or a"
                        + " definition of one.");
        field(set, inception, "Criterion inputs",
                "The input kinds the criterion reads, by reference.");
        field(set, inception, "Criterion review status",
                "How far the review of the criterion has come: a concept.");
        field(set, inception, "Applied method",
                "The decision method that was applied, by reference.");
        field(set, inception, "Applied method version",
                "The STAMP of the version of the method that was applied.");
        field(set, inception, "Recorded outcomes",
                "The criterion outcomes of the record, in the order of the method's criteria, by"
                        + " reference.");
        field(set, inception, "Applied valuation",
                "The valuation coordinate a decision tree was rolled back under, by reference, where"
                        + " the decision rests on a tree. The coordinate is chosen when the tree is"
                        + " evaluated and is never stored on the tree.");
        field(set, inception, "Bound input kind",
                "The input kind of the method that is bound, by reference.");
        field(set, inception, "Bound case component",
                "The component of the case the input kind is bound to, by reference, never as a copy.");
        field(set, inception, "Outcome criterion",
                "The criterion of the method the outcome is of, by reference.");
        field(set, inception, "Outcome value",
                "What the criterion came to: a criterion outcome kind.");
        field(set, inception, "Outcome rationale",
                "Why the criterion came to this outcome. It is an ANF statement, by reference: a"
                        + " narrative statement where nothing better can be written.");
        field(set, inception, "Outcome sources",
                "The sources the rationale cites, by reference.");
        field(set, inception, "Decided alternative",
                "What the reviewer decided: a concept.");
        field(set, inception, "Decision rationale",
                "Why the reviewer decided so. It is an ANF statement, by reference: a narrative"
                        + " statement where nothing better can be written.");

        // ── The patterns ─────────────────────────────────────────────────────
        ConceptFacade definition = set.conceptRef(fqn("Decision method definition"));
        ConceptFacade keeping = set.conceptRef(fqn("Decision record keeping"));
        set.pattern(fqn("Decision method pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Decision method")))
                .purpose(definition)
                .field(set.conceptRef(fqn("Method title")), definition, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Method purpose")), definition, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Informed decision")), definition, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Method criteria")), definition, KernelConcept.COMPONENT_ID_LIST_FIELD)
                .field(set.conceptRef(fqn("Method input kinds")), definition, KernelConcept.COMPONENT_ID_LIST_FIELD)
                .field(set.conceptRef(fqn("Method outcomes")), definition, KernelConcept.CONCEPT_FIELD)
                .synonym("Decision method pattern")
                .definition("One decision method. Its referenced component is the method's concept. Its"
                        + " fields are the title, the purpose, the decision the criteria inform, the"
                        + " criteria in order, the input kinds in order, and the concept whose members"
                        + " are the outcomes.");
        set.pattern(fqn("Method input kind pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Method input kind")))
                .purpose(definition)
                .field(set.conceptRef(fqn("Input class")), definition, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Input required")), definition, KernelConcept.BOOLEAN_FIELD)
                .field(set.conceptRef(fqn("Input prompt")), definition, KernelConcept.STRING)
                .synonym("Method input kind pattern")
                .definition("One input kind of a decision method. Its referenced component is the input"
                        + " kind's concept. Its fields are the concept a bound input must be an instance"
                        + " or a member of, whether the input is required, and the prompt shown for it.");
        set.pattern(fqn("Method criterion pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Method criterion")))
                .purpose(definition)
                .field(set.conceptRef(fqn("Criterion statement")), definition, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Criterion logic")), definition, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Criterion inputs")), definition, KernelConcept.COMPONENT_ID_LIST_FIELD)
                .field(set.conceptRef(fqn("Criterion review status")), definition, KernelConcept.CONCEPT_FIELD)
                .synonym("Method criterion pattern")
                .definition("One criterion of a decision method. Its referenced component is the"
                        + " criterion's concept. Its fields are the statement of what it tests, the"
                        + " expression that evaluates it, the input kinds it reads, and its review"
                        + " status. A likeness between two criteria is an ordinary semantic on the"
                        + " criterion's concept.");
        set.pattern(fqn("Decision record pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Decision record")))
                .purpose(keeping)
                .field(set.conceptRef(fqn("Applied method")), keeping, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Applied method version")), keeping, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Recorded outcomes")), keeping, KernelConcept.COMPONENT_ID_LIST_FIELD)
                .field(set.conceptRef(fqn("Applied valuation")), keeping, KernelConcept.COMPONENT_FIELD)
                .synonym("Decision record pattern")
                .definition("One application of a decision method to a case. Its referenced component"
                        + " is the case's anchor: the component of the case the method was applied to."
                        + " Its fields are the method, the STAMP of the version applied, the criterion"
                        + " outcomes in order, and the valuation coordinate a tree was rolled back"
                        + " under.");
        set.pattern(fqn("Bound input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Bound input")))
                .purpose(keeping)
                .field(set.conceptRef(fqn("Bound input kind")), keeping, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Bound case component")), keeping, KernelConcept.COMPONENT_FIELD)
                .synonym("Bound input pattern")
                .definition("One bound input of a decision record. Its referenced component is the"
                        + " decision record. Its fields are the input kind and the component of the case"
                        + " it is bound to.");
        set.pattern(fqn("Criterion outcome pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Criterion outcome")))
                .purpose(keeping)
                .field(set.conceptRef(fqn("Outcome criterion")), keeping, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Outcome value")), keeping, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Outcome rationale")), keeping, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Outcome sources")), keeping, KernelConcept.COMPONENT_ID_LIST_FIELD)
                .synonym("Criterion outcome pattern")
                .definition("What one criterion came to in a decision record. Its referenced component"
                        + " is the decision record. Its fields are the criterion, the outcome, the"
                        + " rationale, and the sources the rationale cites.");
        set.pattern(fqn("Recorded decision pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Recorded decision")))
                .purpose(keeping)
                .field(set.conceptRef(fqn("Decided alternative")), keeping, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Decision rationale")), keeping, KernelConcept.COMPONENT_FIELD)
                .synonym("Recorded decision pattern")
                .definition("The reviewer's decision in a decision record. Its referenced component is"
                        + " the decision record. Its fields are what was decided and why. When it was"
                        + " decided, and by whom, is the semantic's own STAMP.");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parentFqn, String definition) {
        named(set, stamp, name, name, parentFqn, definition);
    }

    /** A concept whose regular name, the one shown, is shorter than its fully qualified name. */
    private static void named(KnowledgeSet set, ActiveStamp stamp, String name, String shownAs, String parentFqn,
                              String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(shownAs)
                .definition(definition)
                .isA(set.conceptRef(parentFqn));
    }

    private static void field(KnowledgeSet set, ActiveStamp stamp, String name, String definition) {
        concept(set, stamp, name, fqn("Decision method field"), definition);
    }
}
