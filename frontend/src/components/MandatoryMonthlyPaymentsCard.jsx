import { Card, Form, Input, InputNumber, Button } from 'antd';
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons';

function MandatoryMonthlyPaymentsCard() {
  return (
    <Card 
      title={<span className="text-xl md:text-2xl font-bold text-gray-800">Обязательные ежемесячные платежи</span>} 
      className="shadow-sm rounded-xl w-full"
    >
      <Form.List name="monthlyPayments">
        {(fields, { add, remove }) => (
          <div className="flex flex-col gap-4">

            <div className="flex flex-col gap-3 max-h-[180px] overflow-y-auto pr-1 custom-scrollbar">
              {fields.length === 0 ? (
                <div className="text-gray-400 text-center py-4 border border-dashed border-gray-200 rounded-lg">
                  Список пуст. Добавьте платёж.
                </div>
              ) : (
                fields.map(({ key, name, ...restField }) => (
                  <div 
                    key={key} 
                    className="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end bg-gray-50 p-3 rounded-lg border border-gray-100 mr-1"
                  >
                    <div className="sm:col-span-5">
                      <Form.Item
                        {...restField}
                        name={[name, 'name']}
                        label="Название платежа"
                        rules={[{ required: true, message: 'Укажите название' }]}
                        className="mb-0"
                      >
                        <Input placeholder="Например: Кредит, ЖКХ" />
                      </Form.Item>
                    </div>

                    <div className="sm:col-span-4">
                      <Form.Item
                        {...restField}
                        name={[name, 'amount']}
                        label="Сумма"
                        rules={[{ required: true, message: 'Укажите сумму' }]}
                        className="mb-0"
                      >
                        <InputNumber className="w-full" min={0} placeholder="0" addonAfter="₽" />
                      </Form.Item>
                    </div>

                    <div className="sm:col-span-2">
                      <Form.Item
                        {...restField}
                        name={[name, 'day']}
                        label="День (1-31)"
                        rules={[
                          { required: true, message: 'День' },
                          { type: 'number', min: 1, max: 31, message: '1-31' }
                        ]}
                        className="mb-0"
                      >
                        <InputNumber className="w-full" min={1} max={31} placeholder="20" />
                      </Form.Item>
                    </div>

                    <div className="sm:col-span-1 flex justify-center sm:justify-start">
                      <Button 
                        type="text" 
                        danger 
                        icon={<DeleteOutlined />} 
                        onClick={() => remove(name)}
                        className="h-8 w-8 flex items-center justify-center rounded-md hover:bg-red-50"
                      />
                    </div>
                  </div>
                ))
              )}
            </div>

            <Form.Item className="mb-0 mt-2">
              <Button 
                type="dashed" 
                onClick={() => add()} 
                block 
                icon={<PlusOutlined />}
                className="h-10 border-gray-300 text-gray-600 hover:text-blue-500 hover:border-blue-500"
              >
                Добавить ежемесячный платёж
              </Button>
            </Form.Item>

          </div>
        )}
      </Form.List>
    </Card>
  );
}

export default MandatoryMonthlyPaymentsCard;