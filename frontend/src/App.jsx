import { useState } from 'react';
import { Form, Button, message } from 'antd';
import axios from 'axios';
import IncomeAndGoalCard from "./components/IncomeAndGoalCard"
import MandatoryMonthlyPaymentsCard from "./components/MandatoryMonthlyPaymentsCard"
import MandatoryAnnualPaymentsCard from "./components/MandatoryAnnualPaymentsCard"
import ReportPage from "./components/ReportPage";

const API_URL = 'http://localhost:8080/api/wealth-planner';

function App() {

  const [form] = Form.useForm();

  const [currentPage, setCurrentPage] = useState('form');
  const [reportData, setReportData] = useState([]); //данные с бэкенда
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    setLoading(true); 
    
    try {
      
      const formattedRequest = {
  
        salaryAmount: values.salary1Amount || 0,
        secondSalaryAmount: values.hasSecondSalary ? (values.salary2Amount || 0) : 0,
        salaryDay: values.salary1Day || 1,
        secondSalaryDay: values.hasSecondSalary ? (values.salary2Day || 1) : 1,
        financialGoal: {
          totalAmount: values.goalAmount || 0,
          monthlySavings: values.monthlySavings || 0,
          name: values.goalName || "", 
        },

        monthlyPayments: (values.monthlyPayments || []).map(item => ({
          name: item.name || "Платёж",
          amount: item.amount || 0,
          dayOfPayment: item.day || 1
        })),

        annualPayments: (values.yearlyPayments || []).map(item => ({
          name: item.name || "Платёж",
          amount: item.amount || 0,
          monthOfPayment: item.date ? item.date.month() + 1 : 1,
          dayOfPayment: item.date ? item.date.date() : 1
        }))
      };

      console.log("salaryAmount:", formattedRequest.salaryAmount);
      console.log("secondSalaryAmount:", formattedRequest.secondSalaryAmount);
      console.log("salaryDay:", formattedRequest.salaryDay);
      console.log("secondSalaryDay:", formattedRequest.secondSalaryDay);
      console.log("financialGoal:", formattedRequest.financialGoal);
      console.log("monthlyPayments:", formattedRequest.monthlyPayments);
      console.log("annualPayments:", formattedRequest.annualPayments);
      console.log("JSON:", JSON.stringify(formattedRequest, null, 2));

      //POST-запрос
      const response = await axios.post(API_URL, formattedRequest);

      setReportData(response.data);

      setCurrentPage('report');
      message.success('Финансовый план успешно рассчитан!');
      
    } catch (error) {
      console.error("Ошибка при отправке запроса:", error);

      if (error.response && (error.response.status === 422 || error.response.status === 400)) {
        message.error(error.response.data?.message || 'Ошибка валидации: расходы превышают доходы!');
      } else {
        message.error('Не удалось связаться с сервером!!!');
      }
    } finally {
      setLoading(false); 
    }
  };

  if (currentPage === 'report') {
    return (
      <ReportPage 
        dataSource={reportData} 
        onBack={() => setCurrentPage('form')} 
      />
    );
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
              loading={loading}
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
