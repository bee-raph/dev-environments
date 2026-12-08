import { expect, test } from 'vitest';

function sum(left: number, right: number): number {
  return left + right;
}

test('adds two numbers', () => {
  expect(sum(2, 3)).toBe(5);
});
