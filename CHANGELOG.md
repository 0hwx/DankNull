## custom-modsy-1.0.1 (2026-12-11)

### Fixed
- Items moved from the /dank/null to the inventory no longer land in the Backhand off-hand slot when it is empty.
- Shift double click timing reduced (250ms to 150ms), so grabbing several stacks in a row no longer moves every matching item by accident.

** Version custom-modsy **

* Fix item duplication when pulling from the docking station with GregTech item pipes and conveyors. Pipes now only see the extractable part of a slot (real count minus the Keep amount)
* Fix docking station showing the contents of a previously docked dank null after swapping danks
* Add Shift+Double Click on a dank null slot to move all of that item to the inventory. Extraction modes are respected and nothing is voided
* Fix Shift+Click moves creating stacks above the item's max stack size
* Extraction mode and select slot are now rebindable keys, defaulting to R and V. Tooltips show the current binding
* Replace Alt+Click (blocked by some setups) with the rebindable select slot key

--------------------------------------------------------------------------------