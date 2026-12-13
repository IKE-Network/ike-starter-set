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
 * Declares Komet's actions as concepts (ike-lab-documents topic {@code dev-komet-actions}): one
 * shape for what the rules engine offers in a menu and what the assistant calls as a tool, so
 * each kind of action is a concept that Java names through the generated bindings.
 *
 * <p><b>The action branch.</b> {@code Komet action} is the parent, with children by what an
 * action does: read, change, check, navigate. A kind of action is a concept beneath one of them,
 * defined for the clinicians and knowledge architects who use it. Activate and inactivate are
 * the first, as the smallest family the rules engine offers; editing a document block is the
 * first action with an input beyond its subject. {@code Open component} is the first navigate
 * action: the assistant opens a window with it, and a request from outside Komet, such as a link
 * (ike-lab-documents topic {@code dev-komet-links}), may ask for a navigate action and for no other.
 * {@code Open document} is the second: it opens a stored document at a block. {@code Copy link} is
 * the first read action: it makes such a link, and a link cannot ask for it.
 * The storage actions act on whole groups of data:
 * they remove documents saved in files, share documents, make shared ones local, delete them, and
 * import data from a file; exporting such a group is the first read action with a file
 * (IKE-Network/ike-issues#1313).
 *
 * <p><b>The action definition.</b> An {@code Action definition pattern} semantic on each action
 * concept names the pattern its input takes, the pattern its result takes, and the instructions
 * a model needs when it performs the action. A tool's schema comes from the input pattern, its
 * description from the concept's definition and those instructions.
 *
 * <p><b>Inputs and results.</b> Each run's input is a semantic of the action's input pattern whose
 * referenced component is the action's subject; its result is a semantic of the result pattern
 * whose referenced component is that input. An action that takes only its subject uses the
 * {@code Component action input pattern}, and one with parameters has an input pattern of its own
 * ({@code Document block edit input pattern}, {@code Document block insertion input pattern}); one
 * that writes a version reports it in a
 * {@code Version change result pattern}. A failure is a result, never an exception: the outcome
 * says whether the action completed, was refused (nothing written), or failed.
 *
 * <p><b>The fully qualified names are frozen</b> once a checkpoint carries them: every concept and
 * pattern takes the set's derived identity, {@code T5(d890e06f…, "<name> (IkeFoundation)")}, and
 * recorded runs refer to them. Rename a synonym freely; never an FQN.
 */
final class ActionModelSet {

    private static final EntityProxy.Concept IKE_BASE_MODEL_CONCEPT =
            EntityProxy.Concept.make("IKE base model concept", PublicIds.of("bc59d656-83d3-47d8-9507-0e656ea95463"));

    private ActionModelSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        set.concept(fqn("Action model")).at(inception)
                .synonym("Action model")
                .definition("The apparatus that describes what a person or the assistant can do in Komet:"
                        + " the kinds of action, the patterns their inputs and results take, and the"
                        + " definition that ties an action to them.")
                .isA(IKE_BASE_MODEL_CONCEPT);

        // ── The action definition ────────────────────────────────────────────
        concept(set, inception, "Action definition", "Action model",
                "The definition of one kind of action: the patterns its input and result take and how a"
                        + " model should perform it.");
        concept(set, inception, "Action performance", "Action model",
                "Performing a kind of action the same way wherever it is offered — a menu, the"
                        + " assistant, the headless runner: the purpose of the Action definition pattern"
                        + " and its fields.");
        concept(set, inception, "Input pattern", "Action model",
                "The pattern each run's input takes. Its fields are what the action needs besides its"
                        + " subject; a menu gathers them from the person, the assistant fills them as a tool's"
                        + " arguments, and both face the same allowed values.");
        concept(set, inception, "Result pattern", "Action model",
                "The pattern each run's result takes: what the action produced, and whether it completed.");
        concept(set, inception, "Model instructions", "Action model",
                "What a model must know when it performs the action, beyond the action's definition:"
                        + " what to check first, what never to do, how to report.");

        // ── Inputs ───────────────────────────────────────────────────────────
        concept(set, inception, "Action record", "Action model",
                "Recording what was done, to what, by whom and with what outcome, so a run can be"
                        + " audited, replayed or forked: the purpose of the input and result patterns and"
                        + " their fields.");
        concept(set, inception, "Action input", "Action model",
                "One run of an action, as asked for: a semantic of the action's input pattern whose"
                        + " referenced component is the action's subject — a component, a document or"
                        + " journal block, or a node in a logical definition. Its STAMP records who ran it"
                        + " and when; replaying the run performs the action again on this input.");
        concept(set, inception, "Performed action", "Action model",
                "The kind of action a run performed: a concept beneath Komet action.");

        concept(set, inception, "Replacement text", "Action model",
                "The text a run puts in place of its subject's: for a document block, the block's new"
                        + " lines, one per line.");
        concept(set, inception, "Complex concept name", "Action model",
                "The name a run gives the complex concept it creates, written as the concept's fully"
                        + " qualified name and its regular name.");
        concept(set, inception, "Concept set name", "Action model",
                "A name a run gives a concept set. For a set the run makes, it is written as the"
                        + " fully qualified name and the regular name of the concept that names the"
                        + " set; for a set that is there already, as a further regular name.");
        concept(set, inception, "Block kind", "Action model",
                "The kind of block a run adds to a document: a paragraph, a listing, a literal, an"
                        + " admonition, an image, a structured open block or an include line, named by the"
                        + " Document structure concept for it.");
        concept(set, inception, "Acted on together", "Action model",
                "The other groups of data a run acts on in the same step as its subject. When a person"
                        + " removes a folder of documents, the subject is one document in the folder and"
                        + " this field lists the others. Documents acted on together may refer to one"
                        + " another, as the documents of an assembly do, and those references do not stop"
                        + " the run.");
        concept(set, inception, "File location", "Action model",
                "The file a run writes or reads, given as its path on this computer. An exported"
                        + " conversation is written to the file the person chose in the save panel, and an"
                        + " import reads the file the person opened.");
        concept(set, inception, "Replace existing data", "Action model",
                "Whether a run that brings data in removes the copy this knowledge base already has"
                        + " before it reads the file. It is true only when the person was asked and"
                        + " answered Replace.");
        // What reading a document, moving a block and saving a set's members take
        // (IKE-Network/ike-issues#1468, rows AC1, AC4 and EC18).
        concept(set, inception, "First block", "Action model",
                "The first block a run that reads a document shows, counted from 0 in document order."
                        + " A long document is read a page at a time, and each page names the block the"
                        + " next one starts at.");
        concept(set, inception, "Most blocks", "Action model",
                "The most blocks a run that reads a document shows on one page.");
        concept(set, inception, "Outline only", "Action model",
                "Whether a run that reads a document lists its blocks without their lines, for a quick"
                        + " map of a long document.");
        concept(set, inception, "Sought text", "Action model",
                "The text a run looks for in the lines and block titles of a document, whatever its"
                        + " letters' case.");
        concept(set, inception, "Most matches", "Action model",
                "The most matches a run that looks for a text reports.");
        concept(set, inception, "Move up", "Action model",
                "Whether a run moves its block up, to before the block above it. When it is false the"
                        + " block moves down, to after the block below it.");
        concept(set, inception, "Set saved to", "Action model",
                "The concept that names the enumerated set a run saves members to. It is the concept"
                        + " whose specification the members were worked out from, or another set.");

        // ── Results ──────────────────────────────────────────────────────────
        concept(set, inception, "Action result", "Action model",
                "What one run of an action produced: a semantic of the action's result pattern whose"
                        + " referenced component is the run's input.");
        concept(set, inception, "Action outcome", "Action model",
                "Whether a run of an action did what it was asked. A failure is an outcome, reported in"
                        + " the result, never an error raised past it.");
        concept(set, inception, "Action completed", "Action outcome",
                "The run did what it was asked, and its result says what it wrote or found.");
        concept(set, inception, "Action refused", "Action outcome",
                "The run did not start, because its subject or inputs did not allow it — a component"
                        + " already inactive, a value outside the allowed ones. Nothing was written.");
        concept(set, inception, "Action failed", "Action outcome",
                "The run started and could not finish. Nothing it began was committed.");
        concept(set, inception, "Written version", "Action model",
                "The STAMP of the version a run wrote; with the run's subject it names that version.");
        concept(set, inception, "Outcome message", "Action model",
                "Text for the person or the model about the outcome: why the run was refused or"
                        + " failed, or what to look at next. Empty when there is nothing to add.");

        // ── Patterns ─────────────────────────────────────────────────────────
        ConceptFacade definitionPurpose = set.conceptRef(fqn("Action performance"));
        set.pattern(fqn("Action definition pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action definition")))
                .purpose(definitionPurpose)
                .field(set.conceptRef(fqn("Input pattern")), definitionPurpose, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Result pattern")), definitionPurpose, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Model instructions")), definitionPurpose, KernelConcept.STRING)
                .synonym("Action definition pattern")
                .definition("The definition of the action concept it references: the pattern each run's"
                        + " input takes, the pattern its result takes, and the instructions a model needs"
                        + " when it performs the action.");

        ConceptFacade record = set.conceptRef(fqn("Action record"));
        set.pattern(fqn("Component action input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .synonym("Component action input pattern")
                .definition("The input of an action that takes nothing but its subject, the referenced"
                        + " component: the kind of action performed on it.");

        set.pattern(fqn("Document block edit input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Replacement text")), record, KernelConcept.STRING)
                .synonym("Document block edit input pattern")
                .definition("The input of an action that replaces the text of a document block, the"
                        + " referenced component, which is the block's element semantic: the kind of"
                        + " action performed on it and the block's new text.");

        set.pattern(fqn("Document block insertion input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Block kind")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Replacement text")), record, KernelConcept.STRING)
                .synonym("Document block insertion input pattern")
                .definition("The input of an action that adds a block to a document after the referenced"
                        + " component, a block whose members are lines: the kind of action performed, the"
                        + " new block's kind, and its text, one line per line.");

        set.pattern(fqn("ANF statement tree input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("ANF statement tree")), record, KernelConcept.DITREE_FIELD)
                .synonym("ANF statement tree input pattern")
                .definition("The input of an action that writes the tree of an ANF statement: the kind of"
                        + " action performed and the statement's tree. Its referenced component is the"
                        + " statement to edit, or the document block a new statement is added to.");

        set.pattern(fqn("Concept set specification tree input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Concept set specification tree")), record, KernelConcept.DITREE_FIELD)
                .synonym("Concept set specification tree input pattern")
                .definition("The input of an action that writes the tree of a concept set"
                        + " specification: the kind of action performed and the specification's tree."
                        + " Its referenced component is the specification to edit, or the concept"
                        + " that names the set a new specification is added to.");

        set.pattern(fqn("Concept set input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Concept set name")), record, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Concept set specification tree")), record, KernelConcept.DITREE_FIELD)
                .synonym("Concept set input pattern")
                .definition("The input of an action that makes a concept set: the kind of action"
                        + " performed, the set's name and the tree of its specification. Its"
                        + " referenced component is Concept set, which the concept made is a kind of.");

        set.pattern(fqn("Concept set name input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Concept set name")), record, KernelConcept.STRING)
                .synonym("Concept set name input pattern")
                .definition("The input of an action that gives a concept set a further name: the kind"
                        + " of action performed and the name. Its referenced component is the concept"
                        + " that names the set.");

        set.pattern(fqn("Complex concept promotion input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Complex concept name")), record, KernelConcept.STRING)
                .synonym("Complex concept promotion input pattern")
                .definition("The input of an action that promotes an ANF statement's composed topic to a"
                        + " complex concept: the kind of action performed on the statement, the referenced"
                        + " component, and the name of the complex concept it creates.");

        set.pattern(fqn("Data group input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Acted on together")), record, KernelConcept.COMPONENT_ID_SET_FIELD)
                .synonym("Data group input pattern")
                .definition("The input of an action that acts on whole groups of data, such as removing,"
                        + " sharing or deleting documents: the kind of action performed, and the other"
                        + " groups acted on with the referenced component, which is the document or other"
                        + " group itself.");

        set.pattern(fqn("File export input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("File location")), record, KernelConcept.STRING)
                .synonym("File export input pattern")
                .definition("The input of an action that writes data of the knowledge base to a file: the"
                        + " kind of action performed on the referenced component, which is the data"
                        + " written, and where the file goes.");

        set.pattern(fqn("File import input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("File location")), record, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Replace existing data")), record, KernelConcept.BOOLEAN_FIELD)
                .synonym("File import input pattern")
                .definition("The input of an action that reads data into the knowledge base from a file:"
                        + " the kind of action performed, where the file is, and whether the data replaces"
                        + " a copy already here. The referenced component is the module parent the data"
                        + " is kept under, Local module for data that never syncs with the knowledge"
                        + " base.");

        // Reading a document, moving a block and saving a set's members
        // (IKE-Network/ike-issues#1468, rows AC1, AC4 and EC18).
        set.pattern(fqn("Document reading input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("First block")), record, KernelConcept.INTEGER_FIELD)
                .field(set.conceptRef(fqn("Most blocks")), record, KernelConcept.INTEGER_FIELD)
                .field(set.conceptRef(fqn("Outline only")), record, KernelConcept.BOOLEAN_FIELD)
                .synonym("Document reading input pattern")
                .definition("The input of an action that reads a document from the knowledge base: the"
                        + " kind of action performed, the first block shown, the most blocks shown, and"
                        + " whether the blocks are listed without their lines. Its referenced component"
                        + " is the document.");

        set.pattern(fqn("Document search input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Sought text")), record, KernelConcept.STRING)
                .field(set.conceptRef(fqn("Most matches")), record, KernelConcept.INTEGER_FIELD)
                .synonym("Document search input pattern")
                .definition("The input of an action that looks for a text in a document: the kind of"
                        + " action performed, the text sought, and the most matches reported. Its"
                        + " referenced component is the document.");

        set.pattern(fqn("Document block move input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Move up")), record, KernelConcept.BOOLEAN_FIELD)
                .synonym("Document block move input pattern")
                .definition("The input of an action that moves a block of a document among the blocks"
                        + " beside it: the kind of action performed, and whether the block moves up or"
                        + " down. Its referenced component is the block, which is the block's element"
                        + " semantic.");

        set.pattern(fqn("Concept set member save input pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action input")))
                .purpose(record)
                .field(set.conceptRef(fqn("Performed action")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Set saved to")), record, KernelConcept.CONCEPT_FIELD)
                .synonym("Concept set member save input pattern")
                .definition("The input of an action that saves the members of a concept set as an"
                        + " enumerated set: the kind of action performed, and the set the members are"
                        + " saved to. Its referenced component is the concept whose specification the"
                        + " members were worked out from.");

        set.pattern(fqn("Version change result pattern")).at(inception)
                .meaning(set.conceptRef(fqn("Action result")))
                .purpose(record)
                .field(set.conceptRef(fqn("Action outcome")), record, KernelConcept.CONCEPT_FIELD)
                .field(set.conceptRef(fqn("Written version")), record, KernelConcept.COMPONENT_FIELD)
                .field(set.conceptRef(fqn("Outcome message")), record, KernelConcept.STRING)
                .synonym("Version change result pattern")
                .definition("The result of an action that writes a new version of its subject, referencing"
                        + " the run's input: the outcome, the STAMP of the version written (the outcome"
                        + " concept itself when nothing was written), and a message.");

        // ── The action branch ────────────────────────────────────────────────
        concept(set, inception, "Komet action", "Action model",
                "Something a person or the assistant does to the knowledge base through Komet, with a"
                        + " defined input and result: offered in a menu by the rules that decide when it"
                        + " makes sense, and offered to the assistant as a tool under the same rules.");
        concept(set, inception, "Read action", "Komet action",
                "An action that reports on the knowledge base and changes nothing in it.");
        concept(set, inception, "Change action", "Komet action",
                "An action that writes: a new component, or a new version of one. What it writes lands"
                        + " under the edit coordinate, and is uncommitted until the person commits it.");
        concept(set, inception, "Check action", "Komet action",
                "An action that judges content against a rule or a method and reports findings, writing"
                        + " nothing but its result.");
        concept(set, inception, "Navigate action", "Komet action",
                "An action that changes what a person sees — focus, window, layout — and nothing in the"
                        + " knowledge base.");
        concept(set, inception, "Storage action", "Komet action",
                "An action on a whole group of data, such as a document or a conversation. It takes the"
                        + " group out of the knowledge base, brings one in, or changes who else gets it, in"
                        + " one step. Removing a folder of documents saved in files is an example, and so is"
                        + " sharing a document. What it does is complete when the run ends, with nothing"
                        + " left uncommitted for a person to commit.");

        changeAction(set, inception, "Activate component",
                "Makes an inactive component active again: writes a new version of the subject with"
                        + " state active and every field as the latest version has it. Earlier versions,"
                        + " including the inactive one, remain.",
                "Activate only a component the person has asked to restore. Refuse when the subject is"
                        + " already active. Report the version written; the person commits it.");
        changeAction(set, inception, "Inactivate component",
                "Retires a component: writes a new version of the subject with state inactive and every"
                        + " field as the latest version has it. Nothing is deleted; earlier versions remain,"
                        + " and the component can be activated again.",
                "Inactivate only a component the person has asked to retire; disagreement with content is"
                        + " a refutation, not an inactivation. Refuse when the subject is already inactive."
                        + " Report the version written; the person commits it.");
        changeAction(set, inception, "Edit document block", "Document block edit input pattern",
                "Replaces the text of one block of a document materialized from git, a block whose"
                        + " members are lines: an unchanged line keeps its element, a changed line gets a"
                        + " new version of it, a new line gets a provisional element until a commit gives"
                        + " it an identity, and a removed line leaves the block. The edit lands as"
                        + " uncommitted versions in the document's one pending edit, and the person's git"
                        + " commit of the file settles it.",
                "Edit only a block the person has asked to change, and only its text, one line per line;"
                        + " a block keeps at least one line. A block that holds other blocks is not edited"
                        + " as text: edit the blocks it holds. Refuse when an edit of the document by"
                        + " someone else is pending. Report what changed; the edit stays uncommitted until"
                        + " the person commits the document in git.");
        changeAction(set, inception, "Add ANF statement", "ANF statement tree input pattern",
                "Adds an ANF statement to a document block: writes a new semantic of the ANF statement"
                        + " pattern, under the edit coordinate, whose referenced component is the block and"
                        + " whose tree is the given one. The tree must be a well-formed statement: every"
                        + " vertex an ANF meaning, every child one its parent admits, and every attribute's"
                        + " own rules kept. A statement may still lack attributes; it is completed by"
                        + " editing it.",
                "Add a statement only to a block the person has asked you to add it to, and only one"
                        + " the person's text or request supports. Refuse when the subject is not a document"
                        + " block or the tree is not a well-formed statement, saying which rule it breaks."
                        + " Report the version written and the new statement's identifier; the person"
                        + " commits it.");
        changeAction(set, inception, "Edit ANF statement", "ANF statement tree input pattern",
                "Replaces the tree of one ANF statement with a new tree: writes a new version of the"
                        + " statement's semantic, under the edit coordinate, whose tree is the new one. The"
                        + " new tree must be a well-formed statement, as for adding one. A second edit by the"
                        + " same person replaces their pending version rather than stacking on it.",
                "Edit only a statement the person has asked to change. Keep the identity of every"
                        + " vertex you do not change, so its history follows it. Refuse when the new tree"
                        + " is not a well-formed statement, saying which rule it breaks, and when an edit"
                        + " of the statement by someone else is pending. Report the version written; the"
                        + " person commits it.");
        changeAction(set, inception, "Add concept set specification", "Concept set specification tree input pattern",
                "Adds a concept set specification to the concept that names the set: writes a new"
                        + " semantic of the concept set specification pattern, under the edit"
                        + " coordinate, whose referenced component is the concept and whose tree is the"
                        + " given one. The tree must be a well-formed specification: every vertex a"
                        + " meaning the tree has, every child one its parent admits, and every"
                        + " vertex's own rules kept. A concept has one specification, so a concept"
                        + " that has one is edited.",
                "Add a specification only to a concept the person has asked you to make a set of,"
                        + " and name in it only concepts you have found in the knowledge base. Refuse"
                        + " when the subject is not a concept, when the concept already has a"
                        + " specification, and when the tree is not a well-formed specification,"
                        + " saying which rule it breaks. Report the version written and how many"
                        + " concepts the specification selects under the view; the person commits it.");
        changeAction(set, inception, "Edit concept set specification", "Concept set specification tree input pattern",
                "Replaces the tree of one concept set specification with a new tree: writes a new"
                        + " version of the specification's semantic, under the edit coordinate, whose"
                        + " tree is the new one. The new tree must be a well-formed specification, as"
                        + " for adding one. A second edit by the same person replaces their pending"
                        + " version rather than stacking on it.",
                "Edit only a specification the person has asked to change. Keep the identity of"
                        + " every vertex you do not change, so its history follows it. Refuse when the"
                        + " new tree is not a well-formed specification, saying which rule it breaks,"
                        + " and when an edit of the specification by someone else is pending. Report"
                        + " the version written and how many concepts the specification selects under"
                        + " the view; the person commits it.");
        changeAction(set, inception, "Add concept set", "Concept set input pattern",
                "Makes a concept set, as one uncommitted change: writes a new concept with the given"
                        + " name, primitive and a kind of Concept set, and a concept set specification"
                        + " on it whose tree is the given one. The name is the concept's fully"
                        + " qualified name and its regular name. The tree must be a well-formed"
                        + " specification, as for adding one to a concept that is there already. A"
                        + " set that already has a specification is not made again; its specification"
                        + " is edited.",
                "Make a concept set only when the person asks for a set that has no concept yet,"
                        + " and give it the name they gave. Name in the tree only concepts you have"
                        + " found in the knowledge base. Refuse when the name is blank, when the name"
                        + " is that of a concept that is not a concept set, when the set already has"
                        + " a specification, and when the tree is not a well-formed specification,"
                        + " saying which rule it breaks. Report the concept made and how many"
                        + " concepts the specification selects under the view; the person commits"
                        + " it.");
        changeAction(set, inception, "Add concept set name", "Concept set name input pattern",
                "Gives a concept set a further name: writes a new description of the concept that"
                        + " names the set, a regular name acceptable in US English, under the edit"
                        + " coordinate. The names the set already has stay as they are. A name added"
                        + " to a set that is not yet published joins the change that makes the set,"
                        + " so one commit publishes both.",
                "Add a name only to a set the person has asked you to name, in their words. Refuse"
                        + " when the subject is not a concept that names a set, when the name is"
                        + " blank, and when the set already has that name. Report the description"
                        + " written; the person commits it.");
        changeAction(set, inception, "Promote to complex concept", "Complex concept promotion input pattern",
                "Promotes an ANF statement's composed topic to a complex concept, as one uncommitted"
                        + " change: writes a new concept in the Complex concepts module with the given name,"
                        + " its complex concept specification with the composition as its definition and a"
                        + " focused expansion on the composition's parent concept to be finished in the"
                        + " complex concept editor, and a new version of the statement whose topic is the"
                        + " new concept. Instance data keeps a concept, never a composed expression.",
                "Promote only a topic the person has asked to promote, and name the complex concept as"
                        + " the person would. Refuse when the topic is already a single concept, when it"
                        + " names no parent concept, and when an edit of the statement is pending, since the"
                        + " promotion is one change. Report the new concept; the person finishes its"
                        + " expansion and commits it.");
        changeAction(set, inception, "Add document block", "Document block insertion input pattern",
                "Adds a block to a document materialized from git: a new paragraph, listing, literal,"
                        + " admonition, image, structured open block or include line after a block whose"
                        + " members are lines, with the given text. Its lines and the block itself"
                        + " land as provisional elements under the document's one pending edit, written into"
                        + " the parent block's members in place; the person's git commit of the file settles"
                        + " them, and the commit's own identities stand in theirs. The input's subject is the"
                        + " block to insert after; its fields are the new block's kind and its text.",
                "Add a block only where the person has asked for one, and only a paragraph or a listing,"
                        + " one line per line; a listing keeps its delimiters. Insert after a block that holds"
                        + " lines, never after a section or a list: a text that would form two blocks is"
                        + " refused. Refuse when an edit of the document by someone else is pending. Report"
                        + " what was added; the block stays uncommitted until the person commits the document"
                        + " in git.");
        changeAction(set, inception, "Delete document block",
                "Deletes a block of a document materialized from git, a block whose members are lines:"
                        + " its lines leave the document and the block gets an inactive version, in the"
                        + " document's one pending edit, and the blank line that separated it goes with it."
                        + " The person's git commit of the file settles the deletion, which retires the"
                        + " lines where git recorded their removal. Refused for a block holding other"
                        + " blocks: remove its blocks first.",
                "Delete only a block the person has asked to remove, after telling them what goes."
                        + " A block that holds other blocks is emptied block by block. Refuse when an edit of"
                        + " the document by someone else is pending. Report what was removed; the deletion"
                        + " stays uncommitted until the person commits the document in git, and Discard"
                        + " edit brings the block back.");
        changeAction(set, inception, "Edit document sentence", "Document block edit input pattern",
                "Replaces the text of one sentence of a document materialized from git as semantic"
                        + " vertices (IKE-Network/ike-issues#1313): the sentence goes on a line of its own, a"
                        + " part of it on one line whose words survive keeps that line, and only changed text"
                        + " is broken anew, after a clause or a comma. The block's lines are then edited as"
                        + " Edit document block edits them, and the sentence gets a new version under its own"
                        + " identity. The input's subject is the sentence; its text is the replacement.",
                "Edit only a sentence the person has asked to change, and give its whole new text. Refuse"
                        + " a text that would change the document's structure, such as a line that would open"
                        + " a list or a section, and refuse when an edit of the document by someone else is"
                        + " pending. Report what changed; the edit stays uncommitted until the person commits"
                        + " the document in git.");

        // ── Moving a block, saving a set's members, and reading a document ──────────
        // (IKE-Network/ike-issues#1468, rows AC4, EC18 and AC1)
        changeAction(set, inception, "Move document block", "Document block move input pattern",
                "Moves a block of a document materialized from git one place up or down among the"
                        + " blocks beside it: the block changes places with the one above or below it,"
                        + " and its lines and every block inside it move with it. The move lands in the"
                        + " document's one pending edit, and the person's git commit of the file settles"
                        + " it.",
                "Move only a block the person has asked to move, one place at a time. Refuse when the"
                        + " block is the first beside its neighbors and is asked to move up, or the last"
                        + " and is asked to move down, and when an edit of the document by someone else is"
                        + " pending. Report where the block now is; the move stays uncommitted until the"
                        + " person commits the document in git.");
        changeAction(set, inception, "Save concept set members", "Concept set member save input pattern",
                "Saves the members a concept set specification was worked out to have as an enumerated"
                        + " set, as one uncommitted change: a pattern whose purpose is Set membership and"
                        + " whose meaning is the concept that names the set, with a membership on each"
                        + " member. A set that has members already is changed by the difference: a concept"
                        + " that is now a member is given a membership, one that is no longer a member has"
                        + " its membership retired, and every other membership stays as it is. A comment on"
                        + " the pattern says which version of which specification the members were worked"
                        + " out from, under which view, and when they were counted.",
                "Save members only when the person has asked for it, and say first how many are added,"
                        + " how many are retired and how many stay. Refuse when the specification or the"
                        + " concept that names the set is not published, when the set's members have a"
                        + " change waiting to be published, when the concept names more than one enumerated"
                        + " set, and when the save would change nothing. Report what was saved; the person"
                        + " commits it.");
        readAction(set, inception, "Read document", "Document reading input pattern",
                "Reads a document from the knowledge base, with no git and no working tree: its title"
                        + " and commit, then its blocks in document order, each named by its path with its"
                        + " kind, level, title and the lines it contains, and every line with the STAMP"
                        + " that introduced it and its review marks. A long document is read a page at a"
                        + " time. Nothing in the knowledge base changes.",
                "Read a document before you say what it says, who wrote a part of it, or propose an"
                        + " edit to it. Read on from the block the last page named when the document is"
                        + " long. Nothing is written.");
        readAction(set, inception, "Read document block", "Component action input pattern",
                "Reads one block of a document from the knowledge base, with the full provenance of"
                        + " every line: the STAMP that introduced it and its commit summary, the latest"
                        + " version when it differs, each affirmation, refutation and comment with its"
                        + " author, date and text, and the references on the line. Nothing in the knowledge"
                        + " base changes.",
                "Read a block before you propose an edit to it: its lines are the text an edit replaces."
                        + " A block that contains other blocks is read block by block. Nothing is written.");
        readAction(set, inception, "Find in document", "Document search input pattern",
                "Looks for a text in the lines and block titles of a document in the knowledge base,"
                        + " whatever its letters' case. Each match names the block, its kind and the line,"
                        + " with the STAMP that introduced the line and its text. Nothing in the knowledge"
                        + " base changes.",
                "Look for where a document says something before you read the block around it. Refuse"
                        + " when the text sought is blank. Nothing is written.");

        navigateAction(set, inception, "Open component",
                "Opens a concept, a pattern or a semantic in a new window of a journal, under a given"
                        + " view, so the window shows the component as that view shows it. A concept or a"
                        + " pattern opens in its standard window, and a semantic in the window for a"
                        + " semantic. Opening writes nothing to the knowledge base. The assistant opens a"
                        + " window this way, and so does a request from outside Komet, such as a link.",
                "Open a component only when the person asks to see it in Komet, never on your own"
                        + " initiative. Each run opens a new window. Refuse when the subject is not in this"
                        + " knowledge base or is a STAMP. Report the name of what was opened; nothing is"
                        + " written.");

        navigateAction(set, inception, "Open document",
                "Opens a stored document on a card of a journal, at one of its blocks, under a given view,"
                        + " so the card shows the document as that view shows it and the block is in sight."
                        + " The subject is the block. Opening writes nothing to the knowledge base. A request"
                        + " from outside Komet, such as a link to a block, asks for it.",
                "Open a document only when the person asks to see it in Komet, never on your own initiative."
                        + " Each run opens a new card. Refuse when the subject is not a block of a document this"
                        + " knowledge base has stored. Report the document and the block that was opened;"
                        + " nothing is written.");

        readAction(set, inception, "Copy link",
                "Makes a Komet link to a concept, a pattern or a semantic, under a given view: a web link"
                        + " that opens the same component, in the same view, in the Komet of whoever clicks"
                        + " it, to be posted in a message. The link names the knowledge base and its build."
                        + " When what the link shows has changes that are not yet shared, the person who"
                        + " copies it is told that the recipient will not see them. Making a link writes"
                        + " nothing to the knowledge base. It is not a navigate action, so a link cannot ask"
                        + " for it.",
                "Make a link only when the person asks for one. Give the person the link whole, as it is"
                        + " written, and say what the link names. When the result says that changes are not"
                        + " yet shared, tell the person that the recipient will not see them until they are"
                        + " published and synced. Nothing is written.");

        // ── Storage: removing, sharing, exporting and importing groups of data (#1313) ──
        // A person performs each of these; the assistant offers them. The policy on patient data in
        // data kept only in a knowledge base is not settled (IKE-Network/ike-issues#1313).
        storageAction(set, inception, "Remove from knowledge base", "Data group input pattern",
                "Removes documents saved in files from the knowledge base, each with its annotations and"
                        + " narrations, in one step. Their files stay where they are, and opening a file"
                        + " again reads the document back in under the same identities. A single document"
                        + " or a whole folder of them can be removed. The removal is refused when an edit of"
                        + " one of them is not yet saved to its file, when something outside them refers to"
                        + " one of them, or when the data is not saved in a file.",
                "Do not perform this action yourself. Offer it for documents the person has asked to"
                        + " remove, and name them. Never offer it for data that is not saved in a file, such"
                        + " as a conversation: the knowledge base is its only record, and it leaves through"
                        + " the Trash.");
        storageAction(set, inception, "Share document", "Data group input pattern",
                "Shares documents with everyone who syncs the knowledge base, each with the documents it"
                        + " includes. The others can read a shared document and comment on it. Its file"
                        + " stays its record: whoever has the file edits and commits it, and the shared copy"
                        + " follows each commit. Sharing is refused when an edit of one of the documents is"
                        + " not committed, when one refers to local data outside them, or when a file is in"
                        + " a folder without git.",
                "Do not perform this action yourself. Offer it for documents the person has asked to"
                        + " share, name them and the documents they include, and say who gets them. Never"
                        + " offer to share anything about a real patient.");
        storageAction(set, inception, "Make document local", "Data group input pattern",
                "Makes shared documents local. Everyone else who syncs the knowledge base loses them, with"
                        + " what was said of them, at their next sync. Whoever makes a document local keeps"
                        + " it: read from its file where the file is on their computer, and as local data"
                        + " where it is not. It is refused when another shared document includes one of"
                        + " them.",
                "Do not perform this action yourself. Offer it for documents the person has asked to make"
                        + " local, name them, and say that everyone else loses them.");
        storageAction(set, inception, "Delete document", "Data group input pattern",
                "Deletes shared documents for everyone who syncs the knowledge base, or documents kept in"
                        + " this knowledge base alone. A shared document's file stays where it is, and git"
                        + " history still contains what was shared. Nothing else contains a document kept"
                        + " in this knowledge base alone. It is refused when something else refers to one of"
                        + " them, or when another shared document includes one of them.",
                "Do not perform this action yourself. Offer it for documents the person has asked to"
                        + " delete, name them, and say who loses them.");
        readAction(set, inception, "Export to file", "File export input pattern",
                "Writes a group of local data that is not saved in a file to one file, so another"
                        + " knowledge base can import it. A conversation with the assistant is an example."
                        + " The file records the concepts, patterns and modules the data needs, and the"
                        + " data's reach. Nothing in the knowledge base changes.",
                "Do not perform this action yourself. Offer it for the conversation the person is having"
                        + " with you. A document saved in a file is never exported this way: its file is"
                        + " its record.");
        storageAction(set, inception, "Import from file", "File import input pattern",
                "Reads a file written by Export to file into this knowledge base. Before anything is read"
                        + " in, three things are checked. Every concept, pattern and module the file needs"
                        + " must be here. The reach of the data recorded in the file must match the reach"
                        + " of its modules here. The data must not be here already, unless the run replaces it."
                        + " When a check fails, nothing is read in. The data is kept with the knowledge"
                        + " base's own records, so a rebuild of the knowledge base keeps it.",
                "Do not perform this action yourself. Offer it for a file the person has named. Replacing"
                        + " data already here removes it, and only the person does that.");
    }

    static String fqn(String name) {
        return name + " (IkeFoundation)";
    }

    private static void concept(KnowledgeSet set, ActiveStamp stamp, String name, String parent, String definition) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn(parent)));
    }

    /**
     * A storage action whose input takes the named pattern. It writes no version, so its result
     * reports the outcome concept in the {@code Version change result pattern}'s version field, as a
     * refusal does.
     */
    static void storageAction(KnowledgeSet set, ActiveStamp stamp, String name, String inputPattern,
                                      String definition, String modelInstructions) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn("Storage action")))
                .semantic(set.patternRef(fqn("Action definition pattern")),
                        PublicIds.of(set.uuidFor("Action definition: " + name)),
                        set.patternRef(fqn(inputPattern)),
                        set.patternRef(fqn("Version change result pattern")),
                        modelInstructions);
    }

    /**
     * A read action whose input takes the named pattern. It writes nothing to the knowledge base, so
     * its result reports no version.
     */
    static void readAction(KnowledgeSet set, ActiveStamp stamp, String name, String inputPattern,
                                   String definition, String modelInstructions) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn("Read action")))
                .semantic(set.patternRef(fqn("Action definition pattern")),
                        PublicIds.of(set.uuidFor("Action definition: " + name)),
                        set.patternRef(fqn(inputPattern)),
                        set.patternRef(fqn("Version change result pattern")),
                        modelInstructions);
    }

    /** A change action that takes only its subject and reports the version it wrote. */
    static void changeAction(KnowledgeSet set, ActiveStamp stamp, String name, String definition,
                             String modelInstructions) {
        changeAction(set, stamp, name, "Component action input pattern", definition, modelInstructions);
    }

    /** A change action whose input takes the named pattern and that reports the version it wrote. */
    static void changeAction(KnowledgeSet set, ActiveStamp stamp, String name, String inputPattern,
                             String definition, String modelInstructions) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn("Change action")))
                .semantic(set.patternRef(fqn("Action definition pattern")),
                        PublicIds.of(set.uuidFor("Action definition: " + name)),
                        set.patternRef(fqn(inputPattern)),
                        set.patternRef(fqn("Version change result pattern")),
                        modelInstructions);
    }

    /**
     * A read action that takes only its subject. It writes nothing, so its result reports no version,
     * as a navigate action's does.
     */
    private static void readAction(KnowledgeSet set, ActiveStamp stamp, String name, String definition,
                                   String modelInstructions) {
        readAction(set, stamp, name, "Component action input pattern", definition, modelInstructions);
    }

    /**
     * A navigate action that takes only its subject. It writes nothing, so its result reports no
     * version: the {@code Version change result pattern}'s version field holds the outcome concept,
     * as it does for a refusal.
     */
    private static void navigateAction(KnowledgeSet set, ActiveStamp stamp, String name, String definition,
                                       String modelInstructions) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn("Navigate action")))
                .semantic(set.patternRef(fqn("Action definition pattern")),
                        PublicIds.of(set.uuidFor("Action definition: " + name)),
                        set.patternRef(fqn("Component action input pattern")),
                        set.patternRef(fqn("Version change result pattern")),
                        modelInstructions);
    }
}
