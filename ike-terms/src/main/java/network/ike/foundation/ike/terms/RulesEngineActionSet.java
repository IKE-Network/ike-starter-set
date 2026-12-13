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

import dev.ikm.tinkar.entity.builder.ActiveStamp;
import dev.ikm.tinkar.entity.builder.KnowledgeSet;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.KernelConcept;

/**
 * Declares the actions Komet's rules engine offers as concepts (IKE-Network/ike-issues#1468, row
 * AC5; ike-lab-documents topic {@code dev-komet-actions}): thirty actions on a concept's
 * definition, the four that add a concept to a base model or take it out, and the two that make a
 * concept or a pattern from a name. KEC, 2026-12-12: one concept for each thing a menu offers
 * ("36, per menu entry"), "Feature" and not "concrete role", "IKE base model", and the four input
 * patterns in this batch ("Draft four now"), accepted as drafted the same day.
 *
 * <p><b>Each is a kind of {@code Change action}</b>: it writes a new version under the edit
 * coordinate, and the version is uncommitted until the person commits it. A class of Komet's code
 * that a menu offers under two names has a concept for each name, as {@code Activate component}
 * and {@code Inactivate component} share one class.
 *
 * <p><b>The inputs.</b> An action on an axiom takes one of three patterns. Each refers to the
 * semantic of the definition the axiom is in, and names the axiom by the id it keeps from version
 * to version (IKE-Network/ike-issues#1310). The id is written as text: a semantic field has no
 * data type for a bare id. An action that adds an axiom may be given its concept, and a menu that
 * asks a person for none gives the placeholder the action writes today, so one action concept
 * serves the menu and the assistant. A value is written as text, and the kind of action says how
 * it is read. The four base-model actions take only their subject, in the
 * {@code Component action input pattern}.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept and pattern takes the set's derived identity,
 * {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class RulesEngineActionSet {

    private RulesEngineActionSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        // ── What the inputs contain ──────────────────────────────────────────
        concept(set, inception, "Acted-on axiom", "Action model",
                "The axiom of a definition that a run acts on, named by the id the axiom keeps from"
                        + " version to version.");
        concept(set, inception, "Given concept", "Action model",
                "The concept a run gives an axiom: the one it adds beneath the axiom, or the one it"
                        + " puts in the place of the concept the axiom names. A menu that asks a person"
                        + " for none gives the placeholder the action writes today.");
        concept(set, inception, "Given value", "Action model",
                "The value a run gives an axiom, as it was written. The kind of action says how it is"
                        + " read: as a decimal number, a whole number, a truth value or text.");
        concept(set, inception, "Given name", "Action model",
                "The name a run makes a new concept or a new pattern from.");

        // ── The input patterns ───────────────────────────────────────────────
        ConceptFacade record = set.conceptRef(fqn("Action record"));
        set.pattern(fqn("Axiom action input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Acted-on axiom")), record, KernelConcept.STRING)
                .synonym("Axiom action input pattern")
                .definition("The input of an action that takes nothing but an axiom of a definition:"
                        + " the kind of action performed, and the axiom acted on. Its referenced"
                        + " component is the semantic of the definition the axiom is in.");

        set.pattern(fqn("Axiom concept input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Acted-on axiom")), record, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Given concept")), record, KernelConcept.CONCEPT_FIELD)
                .synonym("Axiom concept input pattern")
                .definition("The input of an action that gives an axiom a concept: the kind of action"
                        + " performed, the axiom acted on, and the concept given, which the action adds"
                        + " beneath the axiom or puts in the place of the one the axiom names. Its"
                        + " referenced component is the semantic of the definition the axiom is in.");

        set.pattern(fqn("Axiom value input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Acted-on axiom")), record, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Given value")), record, KernelConcept.STRING)
                .synonym("Axiom value input pattern")
                .definition("The input of an action that gives an axiom a value: the kind of action"
                        + " performed, the axiom acted on, and the value as it was written. The kind of"
                        + " action says whether the value is read as a decimal number, a whole number, a"
                        + " truth value or text. Its referenced component is the semantic of the"
                        + " definition the axiom is in.");

        set.pattern(fqn("New component name input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Given name")), record, KernelConcept.STRING)
                .synonym("New component name input pattern")
                .definition("The input of an action that makes a new concept or a new pattern from a"
                        + " name: the kind of action performed, and the name. Its referenced component"
                        + " is the component the run makes, whose id is given when the run is asked for.");

        // ── Thirty actions on a concept's definition ─────────────────────────
        ActionModelSet.changeAction(set, inception, "Add necessary set", "Axiom action input pattern",
                "Adds an empty necessary set to a concept's definition, beneath the definition root. It"
                        + " is offered only while the definition has none.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. The axiom acted on is the definition root. Name the axiom by its"
                        + " id, read from the definition as it stands. Refuse when the axiom is not the"
                        + " root of the definition. Refuse when the definition already has a necessary"
                        + " set. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add sufficient set", "Axiom action input pattern",
                "Adds an empty sufficient set to a concept's definition, beneath the definition root. A"
                        + " definition may have several.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. The axiom acted on is the definition root. Name the axiom by its"
                        + " id, read from the definition as it stands. Refuse when the axiom is not the"
                        + " root of the definition. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add property set", "Axiom action input pattern",
                "Adds a property set to a concept's definition, beneath the definition root, with one"
                        + " member to start from.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. The axiom acted on is the definition root. Name the axiom by its"
                        + " id, read from the definition as it stands. Refuse when the axiom is not the"
                        + " root of the definition. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add data property set", "Axiom action input pattern",
                "Adds a data property set to a concept's definition, beneath the definition root, with"
                        + " one member to start from.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. The axiom acted on is the definition root. Name the axiom by its"
                        + " id, read from the definition as it stands. Refuse when the axiom is not the"
                        + " root of the definition. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add interval property set", "Axiom action input pattern",
                "Adds an interval property set to a concept's definition, beneath the definition root,"
                        + " with one member to start from.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. The axiom acted on is the definition root. Name the axiom by its"
                        + " id, read from the definition as it stands. Refuse when the axiom is not the"
                        + " root of the definition. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add is-a", "Axiom concept input pattern",
                "Adds an is-a to a necessary or a sufficient set of a concept's definition.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a"
                        + " necessary or a sufficient set. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "Add role", "Axiom concept input pattern",
                "Adds a role to a set or to a role group of a concept's definition: some value of one"
                        + " role type.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a set or"
                        + " a role group. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add role group", "Axiom action input pattern",
                "Adds a role group to a set of a concept's definition, with one role in it to start"
                        + " from.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not a necessary or a"
                        + " sufficient set. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add interval role", "Axiom concept input pattern",
                "Adds an interval role to a set or to a role group of a concept's definition: a role"
                        + " type, a range from a lower to an upper bound, and a unit of measure.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a set or"
                        + " a role group. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Add feature", "Axiom concept input pattern",
                "Adds a feature to a set of a concept's definition: a type, a comparison and a literal"
                        + " value.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a"
                        + " necessary or a sufficient set. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "Change to sufficient set", "Axiom action input pattern",
                "Makes a necessary set of a concept's definition a sufficient set, with its members as"
                        + " they are.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not a necessary set."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change to necessary set", "Axiom action input pattern",
                "Makes a sufficient set of a concept's definition a necessary set, with its members as"
                        + " they are.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not a sufficient set."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change is-a", "Axiom concept input pattern",
                "Replaces the concept an is-a of a concept's definition names with another.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not an is-a."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change role type", "Axiom concept input pattern",
                "Replaces the type of a role of a concept's definition with another concept.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change role restriction", "Axiom concept input pattern",
                "Replaces what a role of a concept's definition is restricted to, its value, with"
                        + " another concept.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change interval role type", "Axiom concept input pattern",
                "Replaces the type of an interval role with another concept.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not an"
                        + " interval role. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change unit of measure", "Axiom concept input pattern",
                "Replaces the unit of measure of an interval role with another concept.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not an"
                        + " interval role. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change feature type", "Axiom concept input pattern",
                "Replaces the type of a feature with another concept.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give a concept you have found in the knowledge base, never one you suppose"
                        + " is there. Refuse when the axiom is not in the definition or is not a"
                        + " feature. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Change comparison", "Axiom concept input pattern",
                "Replaces the comparison of a feature with another: equal to, less than, less than or"
                        + " equal to, greater than, or greater than or equal to.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give one of the five comparisons: equal to, less than, less than or equal"
                        + " to, greater than, or greater than or equal to. Refuse when the axiom is not"
                        + " in the definition or is not a feature, and when the concept given is not a"
                        + " comparison. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set lower bound", "Axiom value input pattern",
                "Sets the lower bound of an interval role to a given number.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not an interval role, and when the value cannot be read as"
                        + " a decimal number. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set upper bound", "Axiom value input pattern",
                "Sets the upper bound of an interval role to a given number.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not an interval role, and when the value cannot be read as"
                        + " a decimal number. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Open lower bound", "Axiom action input pattern",
                "Makes the lower bound of an interval role open: the bound itself is then outside the"
                        + " interval.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not an interval role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Close lower bound", "Axiom action input pattern",
                "Makes the lower bound of an interval role closed: the bound itself is then within the"
                        + " interval.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not an interval role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Open upper bound", "Axiom action input pattern",
                "Makes the upper bound of an interval role open: the bound itself is then outside the"
                        + " interval.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not an interval role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Close upper bound", "Axiom action input pattern",
                "Makes the upper bound of an interval role closed: the bound itself is then within the"
                        + " interval.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Refuse when the axiom is not in the definition or is not an interval role."
                        + " Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set truth value", "Axiom value input pattern",
                "Sets the literal value of a feature to true or to false.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not a feature, and when the value cannot be read as true or"
                        + " false. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set integer value", "Axiom value input pattern",
                "Sets the literal value of a feature to a whole number.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not a feature, and when the value cannot be read as a whole"
                        + " number. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set decimal value", "Axiom value input pattern",
                "Sets the literal value of a feature to a decimal number.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not a feature, and when the value cannot be read as a"
                        + " decimal number. Report the version written; the person commits it.");
        ActionModelSet.changeAction(set, inception, "Set text value", "Axiom value input pattern",
                "Sets the literal value of a feature to the given text.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Give the value as the person wrote it. Refuse when the axiom is not in the"
                        + " definition or is not a feature. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "Remove axiom", "Axiom action input pattern",
                "Removes one axiom from a concept's definition, with everything beneath it. It is"
                        + " offered on every axiom but the definition root.",
                "Change a definition only as the person has asked, and only the definition of a concept"
                        + " they named. Name the axiom by its id, read from the definition as it stands."
                        + " Say what goes with the axiom before you remove it: everything beneath it is"
                        + " removed too. Refuse when the axiom is the definition root or is not in the"
                        + " definition. Report the version written; the person commits it.");

        // ── The base models, and a new concept or pattern from a name ────────
        ActionModelSet.changeAction(set, inception, "Add to Komet base model",
                "Makes a concept a member of the Komet base model: writes a membership semantic for it,"
                        + " or a new active version of the one it has.",
                "Add a concept to the Komet base model only when the person has asked for it. Refuse"
                        + " when the concept is already a member. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "Remove from Komet base model",
                "Takes a concept out of the Komet base model: writes an inactive version of its"
                        + " membership semantic. Nothing is deleted.",
                "Take a concept out of the Komet base model only when the person has asked for it."
                        + " Refuse when the concept is not a member. Report the version written; the"
                        + " person commits it.");
        ActionModelSet.changeAction(set, inception, "Add to IKE base model",
                "Makes a concept a member of the IKE base model: writes a membership semantic for it,"
                        + " or a new active version of the one it has.",
                "Add a concept to the IKE base model only when the person has asked for it. Refuse when"
                        + " the concept is already a member. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "Remove from IKE base model",
                "Takes a concept out of the IKE base model: writes an inactive version of its"
                        + " membership semantic. Nothing is deleted.",
                "Take a concept out of the IKE base model only when the person has asked for it. Refuse"
                        + " when the concept is not a member. Report the version written; the person"
                        + " commits it.");
        ActionModelSet.changeAction(set, inception, "New concept from text", "New component name input pattern",
                "Makes a new concept whose name is the given text, with a definition to start from: a"
                        + " necessary set and a sufficient set.",
                "Make a concept only when the person has asked for one, and name it as they did. Refuse"
                        + " when the name is blank. Report the concept made; the person finishes its"
                        + " definition and commits it.");
        ActionModelSet.changeAction(set, inception, "New pattern from text", "New component name input pattern",
                "Makes a new pattern whose name is the given text. Its meaning, purpose and fields are"
                        + " set afterwards.",
                "Make a pattern only when the person has asked for one, and name it as they did. Refuse"
                        + " when the name is blank. Report the pattern made; the person sets its"
                        + " meaning, purpose and fields and commits it.");
    }

    static String fqn(String name) {
        return ActionModelSet.fqn(name);
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parent, String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn(parent)));
    }
}
