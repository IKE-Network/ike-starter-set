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
 * Declares the names every rule needs (ike-lab-documents topics {@code dev-rules-as-knowledge} and
 * {@code dev-guided-workflow}): a rule is a concept, and so is the set it is written in. KEC
 * accepted these names on 2026-11-17, for the rules of the guided workflow
 * (IKE-Network/ike-issues#1390) and for rules written in Komet (IKE-Network/ike-issues#1391).
 *
 * <p><b>The parents.</b> {@code Komet rule} is the parent of every rule and {@code Komet rule set}
 * the parent of every rule set, under {@code Rule model}. The name is {@code Komet rule} and not
 * {@code Rule}, as an action is a {@code Komet action}: the set already has {@code Constraint Rule}
 * and {@code Match Rule}, which are about the fields of a pattern.
 *
 * <p><b>The text of a rule set.</b> The {@code Rule source pattern} is the pattern of the text of
 * one rule set. One semantic of it is on each rule set concept, and its versions are the versions
 * of the text. Its meaning is {@code Rule source} and its purpose {@code Rule execution}. It has
 * three fields: {@code Rule set text}, the text as it was written, in Java; {@code Declared
 * rules}, the rules the text declares, each a kind of {@code Komet rule}; and {@code Rules API
 * version}, the version of Komet's rules API the text was written for. It has no field for in use
 * or removed: the status of the version says that. KEC accepted these parts on 2026-11-17
 * (IKE-Network/ike-issues#1391).
 *
 * <p><b>Komet's own rules.</b> The thirteen rules the rules engine compiles from code are
 * concepts here, with the four rule sets they are written in (IKE-Network/ike-issues#1468, row
 * AC6). The rules of the guided workflow are in {@link GuidedWorkflowModelSet}, and those of
 * Komet's Claude plugin in {@link ZulipSet}.
 *
 * <p><b>The fully qualified names are frozen</b> once a checkpoint carries them: every concept
 * takes the set's derived identity, {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class RuleModelSet {

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private RuleModelSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        set.concept(fqn("Rule model")).at(inception)
                .synonym("Rule model")
                .definition("The concepts and patterns that describe the rules Komet runs. They are a"
                        + " rule, the set it is written in, and the text of a set.")
                .isA(IKE_BASE_MODEL_CONCEPT);
        set.concept(fqn("Komet rule")).at(inception)
                .synonym("Komet rule")
                .definition("A condition that Komet checks against the facts it is given, with what Komet"
                        + " does when the condition is met. \"A workflow step waits for each step it"
                        + " needs that is not done\" is one.")
                .isA(set.conceptRef(fqn("Rule model")));
        set.concept(fqn("Komet rule set")).at(inception)
                .synonym("Komet rule set")
                .definition("Rules that are written as one text and are put in use together. The rules"
                        + " for the state of a workflow step are one set.")
                .isA(set.conceptRef(fqn("Rule model")));

        // ── The text of a rule set ───────────────────────────────────────────
        set.concept(fqn("Rule source")).at(inception)
                .synonym("Rule source")
                .definition("The text of a rule set, in the form Komet compiles. It is the meaning of the"
                        + " rule source pattern.")
                .isA(set.conceptRef(fqn("Rule model")));
        set.concept(fqn("Rule execution")).at(inception)
                .synonym("Rule execution")
                .definition("Compiling the text of a rule set and running its rules. It is the purpose of"
                        + " the rule source pattern and of its fields.")
                .isA(set.conceptRef(fqn("Rule model")));
        set.concept(fqn("Rule set text")).at(inception)
                .synonym("Rule set text")
                .definition("The text of a rule set as it was written, in Java.")
                .isA(set.conceptRef(fqn("Rule model")));
        set.concept(fqn("Declared rules")).at(inception)
                .synonym("Declared rules")
                .definition("The rules the text of a rule set declares, each a kind of Komet rule.")
                .isA(set.conceptRef(fqn("Rule model")));
        set.concept(fqn("Rules API version")).at(inception)
                .synonym("Rules API version")
                .definition("The version of Komet's rules API the text of a rule set was written for.")
                .isA(set.conceptRef(fqn("Rule model")));

        ConceptFacade execution = set.conceptRef(fqn("Rule execution"));
        set.pattern(fqn("Rule source pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Rule source")))
                .purpose(execution)
                .field(set.conceptRef(fqn("Rule set text")), execution, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Declared rules")), execution, KernelConcept.COMPONENT_ID_SET_FIELD)
                .field(set.conceptRef(fqn("Rules API version")), execution, KernelConcept.STRING)
                .synonym("Rule source pattern")
                .definition("The text of the rule set it references: the text as it was written, the"
                        + " rules the text declares, and the version of Komet's rules API it was"
                        + " written for.");

        kometRules(set, inception);
    }

    /**
     * Komet's own rules and rule sets (IKE-Network/ike-issues#1468, row AC6): the thirteen rules the
     * rules engine compiles from code, and the four sets they are written in. A rule is named by
     * the sentence of what it offers, and a rule set by what its rules are for, with the name
     * Komet shows as its regular name. KEC accepted the names on 2026-12-12 ("Sentences, as
     * drafted"). The name of a rule is how Komet finds its concept, so the label of each rule in
     * code is this name.
     */
    private static void kometRules(KnowledgeSet set, ActiveStamp inception) {
        ruleSet(set, inception, "Rules for a component in focus", "Component focus rules",
                "A rule set that says what Komet offers for the component in focus: to inactivate an"
                        + " active component, to activate an inactive one, and, for a concept, to add it"
                        + " to a base model or take it out of one.");
        rule(set, inception, "An active component can be inactivated",
                "A Komet rule that offers Inactivate component when the component in focus is active.");
        rule(set, inception, "An inactive component can be activated",
                "A Komet rule that offers Activate component when the component in focus is inactive.");
        rule(set, inception, "A concept can join or leave a base model",
                "A Komet rule that offers, for the concept in focus and for each of the two base"
                        + " models, to add the concept when it is not a member and to remove it when it"
                        + " is.");
        ruleSet(set, inception, "Rules for an axiom in focus", "Axiom focus rules",
                "A rule set that says what Komet offers at the axiom of a definition in focus: to"
                        + " remove it, to add sets at the definition root, to add members to a set or a"
                        + " role group, and to change a role, an interval role or a feature.");
        rule(set, inception, "An axiom other than the definition root can be removed",
                "A Komet rule that offers Remove axiom on every axiom of a definition but its root.");
        rule(set, inception, "Sets are added at the definition root",
                "A Komet rule that offers, at the root of a definition, to add a sufficient set, a"
                        + " property set, a data property set and an interval property set, and a"
                        + " necessary set when the definition has none.");
        rule(set, inception, "A necessary or sufficient set can change kind and gain members",
                "A Komet rule that offers, on a necessary or a sufficient set, to change it to the"
                        + " other kind and to add an is-a, a role, an interval role, a role group or a"
                        + " feature.");
        rule(set, inception, "An is-a can be replaced",
                "A Komet rule that offers Change is-a on an is-a of a definition.");
        rule(set, inception, "A role group can gain roles",
                "A Komet rule that offers, on a role group, to add a role, an interval role or a"
                        + " feature.");
        rule(set, inception, "A role's type and restriction can be changed",
                "A Komet rule that offers Change role type and Change role restriction on a role that"
                        + " is not a role group.");
        rule(set, inception, "An interval role's type, unit and bounds can be changed",
                "A Komet rule that offers, on an interval role, to change its type and its unit of"
                        + " measure, to set each bound, and to open or close each bound.");
        rule(set, inception, "A feature's type, comparison and value can be changed",
                "A Komet rule that offers, on a feature, to change its type and its comparison and to"
                        + " set its value.");
        ruleSet(set, inception, "Rules for making a new concept", "New concept rules",
                "A rule set that says what Komet offers when a new concept is asked for with a name: to"
                        + " make the concept from the text.");
        rule(set, inception, "Text can be made into a new concept",
                "A Komet rule that offers New concept from text when a new concept is asked for with a"
                        + " name.");
        ruleSet(set, inception, "Rules for making a new pattern", "New pattern rules",
                "A rule set that says what Komet offers when a new pattern is asked for with a name: to"
                        + " make the pattern from the text.");
        rule(set, inception, "Text can be made into a new pattern",
                "A Komet rule that offers New pattern from text when a new pattern is asked for with a"
                        + " name.");
    }

    /** A rule set: a concept beneath Komet rule set, with the name Komet shows as its regular name. */
    static void ruleSet(KnowledgeSet set, ActiveStamp stamp, String name, String shownAs, String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(shownAs)
                .definition(definition)
                .isA(set.conceptRef(fqn("Komet rule set")));
    }

    /** A rule: a concept beneath Komet rule, named by the sentence of what it offers. */
    static void rule(KnowledgeSet set, ActiveStamp stamp, String name, String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn("Komet rule")));
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }
}
