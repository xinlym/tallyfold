import { Difference, Item, LIMIT, Slip } from '../model/Slip'

const INK: string = '#16191D'
const MUTED: string = '#4D5358'
const BLUE: string = '#0F62FE'
const DARK: string = '#0043CE'
const FIELD: string = '#F2F4F8'
const ERROR: string = '#B81924'

@Entry
@Component
struct Index {
  // Keep rejected drafts editable. Slip only accepts a pair within the limit.
  @State private expected: string = ''
  @State private received: string = ''
  @State private slip: Slip = new Slip()

  private edit(expected: string, received: string): void {
    this.expected = expected
    this.received = received
    this.slip.edit(expected, received)
  }

  @Builder
  editor(label: Resource, left: boolean) {
    Column({ space: 8 }) {
      Text(label).fontSize(16).fontWeight(FontWeight.Medium).fontColor(INK)
      TextArea({ text: left ? this.expected : this.received })
        .accessibilityText(label)
        .height(108)
        .width('100%')
        .fontSize(16)
        .fontColor(INK)
        .backgroundColor(FIELD)
        .borderRadius(0)
        .borderWidth({ bottom: 1 })
        .borderColor('#697077')
        .padding(12)
        .onChange((value: string) => {
          if (left) {
            this.edit(value, this.received)
          } else {
            this.edit(this.expected, value)
          }
        })
      if ((left ? this.expected.length : this.received.length) > LIMIT) {
        Text($r('app.string.too_long')).fontSize(14).fontColor(ERROR)
      }
    }
    .alignItems(HorizontalAlign.Start)
    .width('100%')
  }

  @Builder
  total(label: Resource, quantity: () => number) {
    Column({ space: 4 }) {
      Text(label).fontColor(MUTED).fontSize(15)
      Text(this.slip.ready ? quantity().toString() : '—')
        .fontSize(24).fontWeight(FontWeight.Bold).fontColor(INK)
    }
    .alignItems(HorizontalAlign.Start)
    .layoutWeight(1)
  }

  @Builder
  details(label: Resource, side: Difference) {
    Column() {
      Text(label)
        .fontColor(DARK).fontSize(16).fontWeight(FontWeight.Bold)
        .width('100%').padding(10).backgroundColor('#E5EFFF')
      ForEach(side.rows, (item: Item) => {
        Row({ space: 12 }) {
          Text(item.name).fontSize(16).fontColor(INK).layoutWeight(1)
          Text('× ' + item.quantity.toString()).fontSize(16).fontColor(INK).fontWeight(FontWeight.Medium)
        }
        .width('100%')
        .padding(10)
        Divider().color('#DDE1E6')
      }, (item: Item) => item.name)
      if (side.truncated) {
        Text($r('app.string.preview_limit')).fontSize(14).fontColor(MUTED).margin({ top: 8 })
      }
    }
    .alignItems(HorizontalAlign.Start)
    .width('100%')
  }

  build() {
    Scroll() {
      Column({ space: 16 }) {
        Row({ space: 8 }) {
          Image($r('app.media.app_icon')).width(32).height(32).accessibilityLevel('no')
          Text($r('app.string.app_name')).fontColor(INK).fontSize(22).fontWeight(FontWeight.Bold).layoutWeight(1)
          Button($r('app.string.clear'), { type: ButtonType.Normal })
            .height(48).constraintSize({ minWidth: 64 }).fontSize(16)
            .fontColor(DARK).backgroundColor(Color.White)
            .onClick(() => {
              this.edit('', '')
            })
        }
        .width('100%')
        Text($r('app.string.hint')).fontSize(16).fontColor(MUTED)
        this.editor($r('app.string.expected'), true)
        this.editor($r('app.string.received'), false)
        Button($r('app.string.compare'), { type: ButtonType.Normal })
          .width('100%').height(48).backgroundColor(BLUE).fontColor(Color.White).fontSize(17)
          .enabled(!this.slip.tooLong)
          .onClick(() => {
            this.getUIContext().getFocusController().clearFocus()
            this.slip.compare()
          })
        if (this.slip.blank) {
          Text($r('app.string.blank')).fontSize(16).fontColor(ERROR)
        }
        Row({ space: 8 }) {
          this.total($r('app.string.matched'), () => this.slip.matched)
          this.total($r('app.string.missing'), () => this.slip.missing.count)
          this.total($r('app.string.extra'), () => this.slip.extra.count)
        }
        .width('100%')
        if (this.slip.ready) {
          if (this.slip.missing.count === 0 && this.slip.extra.count === 0) {
            Text($r('app.string.all_match')).fontSize(16).fontColor(DARK)
          }
          if (this.slip.missing.count > 0) {
            this.details($r('app.string.missing'), this.slip.missing)
          }
          if (this.slip.extra.count > 0) {
            this.details($r('app.string.extra'), this.slip.extra)
          }
        }
      }
      .width('100%')
      .alignItems(HorizontalAlign.Start)
      .padding({ left: 16, right: 16, top: 12, bottom: 32 })
    }
    .width('100%').height('100%')
    .align(Alignment.TopStart)
    .backgroundColor(Color.White)
  }
}
