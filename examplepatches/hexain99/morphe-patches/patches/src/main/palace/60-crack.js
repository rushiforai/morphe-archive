// palace.crack: Crack's own concepts, so plugins need not know which module holds what.
//
//   palace.crack.store('useIapStore').getState().setIapSheetVisible(false);
//
// Crack keeps its client state in zustand stores. Each one is exported as a hook named
// use<Name>Store, and the hook itself has getState, setState, and subscribe.
(function () {
  const palace = globalThis.palace;
  if (palace.crack) return;

  const { lookupModule, withProps } = palace.modules;

  const stores = new Map();

  palace.crack = {
    /** Returns the store Crack exports as `name`. Throws until the store's module has initialized. */
    store(name) {
      let store = stores.get(name);
      if (!store) {
        const [exports] = lookupModule(withProps(name));
        store = exports && exports[name];
        if (typeof store !== 'function' || typeof store.getState !== 'function') {
          throw new Error(`palace.crack.store: ${name} has not loaded yet, or is not a store`);
        }
        stores.set(name, store);
      }
      return store;
    },
  };
})();
