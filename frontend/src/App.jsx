import { useState } from 'react';
import { Form, Button } from 'antd';
import IncomeAndGoalCard from "./components/IncomeAndGoalCard"
import MandatoryMonthlyPaymentsCard from "./components/MandatoryMonthlyPaymentsCard"
import MandatoryAnnualPaymentsCard from "./components/MandatoryAnnualPaymentsCard"
import ReportPage from "./components/ReportPage";

function App() {

  const [form] = Form.useForm();

  const [currentPage, setCurrentPage] = useState('form');

  const onFinish = (values) => {
    console.log("Все собранные данные формы для отправки на бэк:", values);
    setCurrentPage('report');
  };

  if (currentPage === 'report') {
    return <ReportPage onBack={() => setCurrentPage('form')} />;
  }

  return (
    <div className="min-h-screen bg-gray-50 p-6 md:p-12 flex flex-col items-center justify-center">
      
      <Form 
        form={form} 
        layout="vertical" 
        onFinish={onFinish}
        className="w-full max-w-7xl flex flex-col gap-10" 
      >

        <div className="grid grid-cols-1 md:grid-cols-2 gap-8 items-stretch">
          
          {/*левая часть*/}
          <div className="flex h-full">
            <IncomeAndGoalCard />
          </div>

          {/*правая часть*/}
          <div className="flex flex-col justify-between gap-6 h-full w-full">

            <div className="w-full">
              <MandatoryMonthlyPaymentsCard />
            </div>

            <div className="w-full">
              <MandatoryAnnualPaymentsCard />
            </div>

          </div>

        </div>

        {/*кнопка*/}
        <div className="flex justify-center">
          <Form.Item className="mb-0 w-full max-w-md">
            <Button 
              type="primary" 
              htmlType="submit" 
              size="large" 
              block 
              className="h-12 text-lg font-semibold bg-blue-600 hover:bg-blue-500 rounded-xl shadow-md"
            >
              Построить план
            </Button>
          </Form.Item>
        </div>

      </Form>
    </div>
  )
}

export default App
