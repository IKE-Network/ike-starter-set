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

/**
 * Declares what Komet's Claude plugin offers for the component in focus, in a section of its own
 * (IKE-Network/ike-issues#1468, rows AC5 and AC6; KEC 2026-12-12: "Starter set"): three actions,
 * the three rules that offer them, and the rule set the rules are written in.
 *
 * <p><b>The actions.</b> None changes the knowledge base. {@code Post component to Zulip} and
 * {@code Copy component as HTML} are read actions, and {@code Configure Zulip connection} is a
 * navigate action, since it opens a dialog. Each takes only its subject, in the
 * {@code Component action input pattern}, and its result reports no version: the
 * {@code Version change result pattern}'s version field contains the outcome concept, as it does
 * for a refusal.
 *
 * <p><b>The fully qualified names are frozen</b> once a published knowledge base carries them:
 * every concept takes the set's derived identity, {@code T5(d890e06f…, "<name> (IkeFoundation)")}.
 */
final class ZulipSet {

    private ZulipSet() {
    }

    /**
     * Composes this section's declarations into the session.
     *
     * @param set the knowledge set (the session)
     */
    static void compose(KnowledgeSet set) {
        ActiveStamp inception = Ike.INCEPTION;

        // ── The actions ──────────────────────────────────────────────────────
        action(set, inception, "Post component to Zulip", "Read action",
                "Posts the state of a component and its history to Zulip, as a message others can read:"
                        + " its name, its identifier, its STAMP and the versions it has had, as the view"
                        + " shows them. A person who has not set up the Zulip connection is asked for it"
                        + " first. Nothing in the knowledge base changes.",
                "Post a component only when the person has asked for it, and say where the message"
                        + " goes. Never post anything about a real patient. Report the message posted, or"
                        + " why the post failed; nothing is written.");
        action(set, inception, "Configure Zulip connection", "Navigate action",
                "Opens the dialog in which a person sets up Komet's connection to Zulip. It shows the"
                        + " values kept today, and what the person enters takes their place. Nothing in"
                        + " the knowledge base changes.",
                "Do not perform this action yourself. Offer it when the person asks to post to Zulip"
                        + " and no connection is set up. Never ask the person for the key of the connection"
                        + " in the conversation: the dialog takes it.");
        action(set, inception, "Copy component as HTML", "Read action",
                "Copies a component to the clipboard as HTML, to be pasted into an email: its name,"
                        + " its parents, its definition and its STAMP, as the view shows them. Nothing in"
                        + " the knowledge base changes.",
                "Copy a component only when the person has asked for it. Report what was copied;"
                        + " nothing is written.");

        // ── The rule set and its rules ───────────────────────────────────────
        RuleModelSet.ruleSet(set, inception, "Rules for sending to Zulip", "Zulip rules",
                "A rule set of Komet's Claude plugin that says what Komet offers for the component in"
                        + " focus: to post its state and history to Zulip, to set up the Zulip"
                        + " connection, and to copy it as HTML.");
        RuleModelSet.rule(set, inception, "A component's state and history can be posted to Zulip",
                "A Komet rule that offers Post component to Zulip for the component in focus.");
        RuleModelSet.rule(set, inception, "The Zulip connection can be set up from any component",
                "A Komet rule that offers Configure Zulip connection whenever a component is in focus.");
        RuleModelSet.rule(set, inception, "A component can be copied as HTML",
                "A Komet rule that offers Copy component as HTML for the component in focus.");
    }

    static String fqn(String name) {
        return ActionModelSet.fqn(name);
    }

    /** An action that takes only its subject and writes nothing, beneath the named kind of action. */
    private static void action(KnowledgeSet set, ActiveStamp stamp, String name, String kind, String definition,
                               String modelInstructions) {
        set.concept(fqn(name)).at(stamp)
                .synonym(name)
                .definition(definition)
                .isA(set.conceptRef(fqn(kind)))
                .semantic(set.patternRef(fqn("Action definition pattern")),
                        PublicIds.of(set.uuidFor("Action definition: " + name)),
                        set.patternRef(fqn("Component action input pattern")),
                        set.patternRef(fqn("Version change result pattern")),
                        modelInstructions);
    }
}
