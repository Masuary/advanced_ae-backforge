package net.pedroksl.advanced_ae.api;

import net.pedroksl.advanced_ae.gui.SetAmountMenu;

/**
 * Interface used to mark menus that make use of the {@link SetAmountMenu}.
 */
public interface ISetAmountMenuHost {

    /**
     * Method called when trying to return to the correct menu.
     * Implementors should open the correct menu from this call.
     */
    void returnFromSetAmountMenu();
}
