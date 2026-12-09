package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Creates the standard guardian that patrols the catacombs. Its behaviour comes from the level's
 * movement strategy, not from the enemy object itself.
 */
public class GuardianEnemyFactory extends EnemyFactory {

    /**
     * Creates a guardian.
     *
     * @param start the cell the guardian starts on
     * @return a new enemy standing on {@code start}
     */
    @Override
    protected Enemy createEnemy(Position start) {
        return new Enemy(start);
    }
}
