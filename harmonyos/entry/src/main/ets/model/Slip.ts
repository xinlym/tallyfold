export const LIMIT: number = 50000
const PREVIEW: number = 20

export class Item {
  name: string
  quantity: number

  constructor(name: string, quantity: number) {
    this.name = name
    this.quantity = quantity
  }
}

export class Difference {
  count: number = 0
  rows: Item[] = []
  truncated: boolean = false

  add(name: string, quantity: number): void {
    if (quantity === 0) return
    this.count += quantity
    if (this.rows.length < PREVIEW) {
      this.rows.push(new Item(name, quantity))
    } else {
      this.truncated = true
    }
  }
}

// Character.isWhitespace || Character.isSpaceChar in the shared Java model.
function space(c: number): boolean {
  return (c >= 9 && c <= 13) || (c >= 28 && c <= 32) || c === 0xa0 || c === 0x1680 ||
    (c >= 0x2000 && c <= 0x200a) || c === 0x2028 || c === 0x2029 || c === 0x202f ||
    c === 0x205f || c === 0x3000
}

function count(text: string): Map<string, number> {
  const items = new Map<string, number>()
  const lines = text.split(new RegExp('[\r\n]'))
  for (const line of lines) {
    let start = 0
    let end = line.length
    while (start < end && space(line.charCodeAt(start))) start++
    while (end > start && space(line.charCodeAt(end - 1))) end--
    if (start < end) {
      const name = line.substring(start, end)
      items.set(name, (items.get(name) ?? 0) + 1)
    }
  }
  return items
}

export class Slip {
  expected: string = ''
  received: string = ''
  tooLong: boolean = false
  blank: boolean = false
  ready: boolean = false
  matched: number = 0
  missing: Difference = new Difference()
  extra: Difference = new Difference()

  edit(expected: string, received: string): void {
    this.ready = false
    this.blank = false
    this.matched = 0
    this.missing = new Difference()
    this.extra = new Difference()
    this.tooLong = expected.length > LIMIT || received.length > LIMIT
    if (this.tooLong) return
    this.expected = expected
    this.received = received
  }

  compare(): void {
    if (this.tooLong || this.ready) return
    const expected = count(this.expected)
    const received = count(this.received)
    expected.forEach((quantity: number, name: string) => {
      const got = received.get(name) ?? 0
      const pairs = Math.min(quantity, got)
      this.matched += pairs
      this.missing.add(name, quantity - pairs)
      if (pairs > 0) received.set(name, got - pairs)
    })
    received.forEach((quantity: number, name: string) => {
      this.extra.add(name, quantity)
    })
    this.blank = expected.size === 0 && received.size === 0
    this.ready = !this.blank
  }
}
