module.exports = {
  forbidden: [
    { name: 'react-is-independent-of-visual-adapters', severity: 'error', from: { path: '^packages/react/src/' }, to: { path: '^(packages/(native|antd)/|node_modules/antd/)' } },
    { name: 'native-is-independent-of-antd', severity: 'error', from: { path: '^packages/native/src/' }, to: { path: '^(packages/antd/|node_modules/antd/)' } },
    { name: 'antd-is-independent-of-native', severity: 'error', from: { path: '^packages/antd/src/' }, to: { path: '^packages/native/' } },
    { name: 'modules-do-not-depend-on-examples', severity: 'error', from: { path: '^packages/' }, to: { path: '^\\.\\./examples/' } },
    { name: 'core-is-independent', severity: 'error', from: { path: '^packages/core/src/' }, to: { pathNot: '^packages/core/src/' } },
    { name: 'no-cycles', severity: 'error', from: {}, to: { circular: true } },
    { name: 'no-unresolved', severity: 'error', from: {}, to: { couldNotResolve: true } },
  ],
  options: { tsPreCompilationDeps: true, doNotFollow: { path: 'node_modules' }, tsConfig: { fileName: 'tsconfig.architecture.json' } },
};
