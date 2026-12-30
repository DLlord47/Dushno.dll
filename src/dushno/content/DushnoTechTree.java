package dushno.content;

import arc.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.type.*;

public class DushnoTechTree extends TechTree{
    /** Changes the root node of the given planet to the given content. */
    public static void changeRoot(Planet planet, UnlockableContent root){
        TechNode old = planet.techTree;

        TechNode rootNode = nodeRoot(old.name, root, old.requiresUnlock, () -> {});
        rootNode.children.add(old);
        rootNode.children.addAll(old.children);
        rootNode.children.each(n -> n.parent = rootNode);

        old.name = null;
        old.requiresUnlock = true;
        old.children.clear();

        TechTree.roots.remove(old);
        planet.techTree = rootNode;
    }

    /** Sets the given target as context, then runs given code. */
    public static void addNode(UnlockableContent target, Runnable change){
        Reflect.set(TechTree.class, "context", target.techNode);
        change.run();
    }

    /** Moves the target after the specified destination node. */
    public static void moveNode(UnlockableContent target, UnlockableContent destination){
        addNode(destination, () ->
            moveNode(target)
        );
    }

    /** Moves the target after the current context node. */
    public static void moveNode(UnlockableContent target){
        target.techNode.parent.children.remove(target.techNode);
        context().children.add(target.techNode);
        target.techNode.parent = context();
    }

    /** Adds objectives to the target node. */
    public static void addObjectives(UnlockableContent target, Objectives.Objective... objectives){
        target.techNode.objectives.add(objectives);
    }

    /** Moves the target after the current context node, then executes the given code with the target as context. */
    public static void moveNode(UnlockableContent target, Runnable change){
        moveNode(target);
        addNode(target, change);
    }

    public static void load(){
        // TODO: tech tree changes for Dushno.dll content.
    }
}
