import { Card, Form, Input, InputNumber, Checkbox } from 'antd';

function IncomeAndGoalCard() {

  const [form] = Form.useForm();

  const hasSecondSalary = Form.useWatch('hasSecondSalary', form);

  return (
      <Card title={<span className="text-xl md:text-2xl font-bold text-gray-800">Доходы и Финансовая цель</span>} 
      className="shadow-md rounded-lg"
      style={{ width: '100%', maxWidth: '1000px' }}>
        
        <Form
          form={form}
          layout="vertical"
          initialValues={{ hasSecondSalary: false }}
        > 

        {/*финансовая цель*/}
        <div className="mb-6">
          <h3 className="text-base font-semibold mb-3 text-gray-700 border-b pb-1">
            Финансовая цель
          </h3>
          
          <Form.Item
            label="Наименование цели"
            name="goalName"
            rules={[{ required: true, message: 'Введите название цели' }]}
          >
            <Input placeholder="Например: Покупка ноутбука" />
          </Form.Item>

          <Form.Item
            label="Целевая сумма накопления"
            name="goalAmount"
            rules={[{ required: true, message: 'Укажите сумму' }]}
          >
            <InputNumber
              className="w-full"
              min={0}
              placeholder="0"
              addonAfter="₽"
            />
          </Form.Item>

          <Form.Item
            label="Сколько откладывать каждый месяц"
            name="monthlySavings"
            rules={[{ required: true, message: 'Укажите сумму отчислений' }]}
          >
            <InputNumber
              className="w-full"
              min={0}
              placeholder="0"
              addonAfter="₽"
            />
          </Form.Item>
        </div>

        {/*зарплата*/}
        <div>
          <h3 className="text-base font-semibold mb-3 text-gray-700 border-b pb-1">
            Заработная плата
          </h3>

          <div className="grid grid-cols-2 gap-4">
            <Form.Item
              label="Размер первой ЗП"
              name="salary1Amount"
              rules={[{ required: true, message: 'Введите размер ЗП' }]}
            >
              <InputNumber className="w-full" min={0} placeholder="0" addonAfter="₽" />
            </Form.Item>

            <Form.Item
              label="День выплаты (1-31)"
              name="salary1Day"
              rules={[
                { required: true, message: 'Укажите день' },
                { type: 'number', min: 1, max: 31, message: 'От 1 до 31' }
              ]}
            >
              <InputNumber className="w-full" min={1} max={31} placeholder="15" />
            </Form.Item>
          </div>

          {/*флажок для активации второй зарплаты*/}
          <Form.Item name="hasSecondSalary" valuePropName="checked" className="mb-3">
            <Checkbox>Две выплаты в месяц (аванс / вторая ЗП)</Checkbox>
          </Form.Item>

          {hasSecondSalary && (
            <div className="grid grid-cols-2 gap-4 bg-gray-50 p-3 rounded-md border border-dashed border-gray-200 animate-fadeIn">
              <Form.Item
                label="Размер второй ЗП"
                name="salary2Amount"
                rules={[{ required: true, message: 'Введите размер второй ЗП' }]}
              >
                <InputNumber className="w-full" min={0} placeholder="0" addonAfter="₽" />
              </Form.Item>

              <Form.Item
                label="День выплаты (1-31)"
                name="salary2Day"
                rules={[
                  { required: true, message: 'Укажите день' },
                  { type: 'number', min: 1, max: 31, message: 'От 1 до 31' }
                ]}
              >
                <InputNumber className="w-full" min={1} max={31} placeholder="30" />
              </Form.Item>
            </div>
          )}
        </div>
      </Form>
      </Card>
  )
}

export default IncomeAndGoalCard