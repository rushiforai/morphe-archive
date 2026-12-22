// palace.patcher: hooks a function that is a property of an object, such as a module's export.
//
//   const { before, after, instead } = palace.patcher;
//
//   before(api, 'send', (args) => [args[0].trim()]);          // return an array to replace the arguments
//   after(api, 'send', (result, args) => result ?? 'empty');  // return a value to replace the result
//   instead(api, 'send', (args, original) => original(...args));
//
// Each returns a function that removes the hook. Hooks see the caller's `this`, and constructors can
// be hooked too. On one function, before hooks run first, in the order they were added. Then the
// newest instead hook runs, and its `original` continues to the next one, ending at the real
// function. After hooks run last, in the order they were added.
//
// A before or after hook that returns nothing leaves the arguments or result as they are, and one
// that throws is logged and skipped. An instead hook replaces the call, so what it throws reaches
// the caller.
//
// The first hook swaps parent[key] for a Proxy of the function, which reads and compares like the
// original. Code that saved the function before the hook keeps calling the unhooked one.
(function () {
  const palace = globalThis.palace;
  if (palace.patcher) return;

  const logger = palace.createLogger('Palace');

  /** Proxy -> the state of the function it stands in for. */
  const states = new WeakMap();

  function run(state, receiver, args, callTarget) {
    state.before.slice().forEach((hook) => {
      try {
        const replaced = hook.call(receiver, args);
        if (Array.isArray(replaced)) args = replaced;
      } catch (e) {
        logger.error(`before hook on ${String(state.key)} failed: ${(e && e.stack) || e}`);
      }
    });

    const hooks = state.instead.slice();
    function callFrom(index, callArgs) {
      if (index === hooks.length) return callTarget(callArgs);
      return hooks[index].call(receiver, callArgs, function () {
        return callFrom(index + 1, Array.prototype.slice.call(arguments));
      });
    }
    let result = callFrom(0, args);

    state.after.slice().forEach((hook) => {
      try {
        const replaced = hook.call(receiver, result, args);
        if (replaced !== undefined) result = replaced;
      } catch (e) {
        logger.error(`after hook on ${String(state.key)} failed: ${(e && e.stack) || e}`);
      }
    });
    return result;
  }

  function stateOf(parent, key) {
    const current = parent[key];
    const existing = states.get(current);
    if (existing && existing.parent === parent && existing.key === key) return existing;
    if (typeof current !== 'function') throw new TypeError(`palace.patcher: ${String(key)} is not a function`);

    const state = {
      parent,
      key,
      target: current,
      // A re-export is a getter; restoring puts it back.
      descriptor: Object.getOwnPropertyDescriptor(parent, key),
      before: [],
      instead: [],
      after: [],
    };
    state.proxy = new Proxy(current, {
      apply: (target, receiver, args) => run(state, receiver, args, (callArgs) => Reflect.apply(target, receiver, callArgs)),
      construct: (target, args, newTarget) =>
        run(state, undefined, args, (callArgs) => Reflect.construct(target, callArgs, newTarget)),
    });
    states.set(state.proxy, state);
    Object.defineProperty(parent, key, {
      value: state.proxy,
      writable: true,
      enumerable: state.descriptor ? state.descriptor.enumerable : true,
      configurable: true,
    });
    return state;
  }

  function restore(state) {
    if (state.before.length || state.instead.length || state.after.length) return;
    states.delete(state.proxy);
    // Leave the property alone when other code replaced it in the meantime.
    if (state.parent[state.key] !== state.proxy) return;
    if (state.descriptor) Object.defineProperty(state.parent, state.key, state.descriptor);
    else delete state.parent[state.key];
  }

  function hooker(kind, newestFirst) {
    return function (parent, key, hook) {
      const state = stateOf(parent, key);
      if (newestFirst) state[kind].unshift(hook);
      else state[kind].push(hook);

      let removed = false;
      return () => {
        if (removed) return;
        removed = true;
        state[kind].splice(state[kind].indexOf(hook), 1);
        restore(state);
      };
    };
  }

  palace.patcher = {
    before: hooker('before', false),
    instead: hooker('instead', true),
    after: hooker('after', false),
  };
})();
