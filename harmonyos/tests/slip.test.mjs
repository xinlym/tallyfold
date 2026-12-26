import test from 'node:test'
import assert from 'node:assert/strict'
import { Slip } from '../entry/src/main/ets/model/Slip.ts'

function compare(expected, received) {
  const slip = new Slip()
  slip.edit(expected, received)
  slip.compare()
  return slip
}

function totals(slip) {
  return [slip.matched, slip.missing.count, slip.extra.count]
}

function rows(side) {
  return side.rows.map(row => [row.name, row.quantity])
}

test('units match once and differences are grouped in first-seen order', () => {
  const slip = compare('Bolt\nBolt\nSeal\nSeal\nSeal\n007', 'Bolt\nSeal\n007\nClip')
  assert.equal(slip.ready, true)
  assert.deepEqual(totals(slip), [3, 3, 1])
  assert.deepEqual(rows(slip.missing), [['Bolt', 1], ['Seal', 2]])
  assert.deepEqual(rows(slip.extra), [['Clip', 1]])
  slip.compare()
  assert.deepEqual(totals(slip), [3, 3, 1])
})

test('mixed line endings, leading zeros, case and internal whitespace', () => {
  const slip = compare(' 007\r\n\rBolt\nA  B\n　封条\xa0\n新\t品\n', '7\nbolt\rA B\r\n\t封条\n新\t品')
  assert.deepEqual(totals(slip), [2, 3, 3])
  assert.deepEqual(rows(slip.missing), [['007', 1], ['Bolt', 1], ['A  B', 1]])
  assert.deepEqual(rows(slip.extra), [['7', 1], ['bolt', 1], ['A B', 1]])
})

test('edge whitespace follows Java, including separators but excluding BOM', () => {
  const slip = compare('\x1cA\u202f\n\xa0\n\ufeffB', 'A\nB')
  assert.deepEqual(totals(slip), [1, 1, 1])
  assert.deepEqual(rows(slip.missing), [['\ufeffB', 1]])
})

test('two blank lists need input, one blank list is valid', () => {
  for (const slip of [compare('', ''), compare('\n\t　', ' \r\n')]) {
    assert.equal(slip.blank, true)
    assert.equal(slip.ready, false)
  }
  const extra = compare('', 'x\ny\nx')
  assert.deepEqual(totals(extra), [0, 0, 3])
  assert.deepEqual(rows(extra.extra), [['x', 2], ['y', 1]])
  assert.deepEqual(totals(compare('x\nx', '')), [0, 2, 0])
})

test('editing invalidates counts and rows until the next comparison', () => {
  const slip = compare('A\nB', 'A\nC')
  slip.edit('A', 'A\n')
  assert.equal(slip.ready, false)
  assert.deepEqual(totals(slip), [0, 0, 0])
  assert.deepEqual(rows(slip.missing), [])
  assert.deepEqual(rows(slip.extra), [])
  slip.compare()
  assert.equal(slip.ready, true)
  assert.deepEqual(totals(slip), [1, 0, 0])
  slip.edit('', '')
  assert.equal(slip.blank, false)
  assert.equal(slip.ready, false)
})

test('50,000 UTF-16 units per side, reject the whole edit and recover', () => {
  const full = '📦'.repeat(25000)
  const slip = compare(full, full)
  assert.deepEqual(totals(slip), [1, 0, 0])
  for (const [left, right] of [[full + 'x', 'A'], ['B', full + ' ']]) {
    slip.edit(left, right)
    slip.compare()
    assert.equal(slip.tooLong, true)
    assert.equal(slip.ready, false)
    assert.equal(slip.expected, full)
    assert.equal(slip.received, full)
    assert.deepEqual(totals(slip), [0, 0, 0])
  }
  slip.edit('007', '7')
  assert.equal(slip.tooLong, false)
  slip.compare()
  assert.deepEqual(totals(slip), [0, 1, 1])
})

test('each detail preview is bounded without losing quantities', () => {
  const names = Array.from({ length: 1000 }, (_, i) => String(i))
  const slip = compare(names.join('\n') + '\n0', names.map(x => 'x' + x).join('\n'))
  assert.deepEqual(totals(slip), [0, 1001, 1000])
  for (const side of [slip.missing, slip.extra]) {
    assert.equal(side.rows.length, 20)
    assert.equal(side.truncated, true)
  }
  assert.deepEqual(rows(slip.missing)[0], ['0', 2])
  assert.equal(compare(names.slice(0, 20).join('\n'), '').missing.truncated, false)
})
