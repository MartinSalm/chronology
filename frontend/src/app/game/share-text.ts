export function shareText(heading: string, tries: boolean[][], siteUrl: string): string {
  const lines = tries.map((tryResult) =>
    tryResult.map((rightPlace) => (rightPlace ? '🟩' : '🟨')).join(''),
  );
  return [heading, ...lines, siteUrl].join('\n');
}
