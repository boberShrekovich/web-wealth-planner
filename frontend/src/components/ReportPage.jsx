import { Card, Table, Button, Statistic } from 'antd';
import { ArrowLeftOutlined, CalendarOutlined } from '@ant-design/icons';

function ReportPage({ dataSource, onBack }) {

  const targetDateRaw = dataSource && dataSource.length > 0 ? dataSource[dataSource.length - 1].date : null;
  const targetDateFormatted = targetDateRaw 
    ? new Date(targetDateRaw).toLocaleDateString('ru-RU', { day: 'numeric', month: 'long', year: 'numeric' })
    : 'Не определена';

  const columns = [
    { 
      title: 'Дата', 
      dataIndex: 'date', 
      key: 'date',
      render: (text) => text ? new Date(text).toLocaleDateString('ru-RU') : '—'
    },
    { 
      title: 'Зарплата', 
      dataIndex: 'salary', 
      key: 'salary',
      render: (val) => val > 0 ? `${val.toLocaleString()} ₽` : '—'
    },
    { 
      title: 'Ежемесячный платеж', 
      dataIndex: 'monthlyPayment', 
      key: 'monthlyPayment',
      render: (val) => val > 0 ? `${val.toLocaleString()} ₽` : '—'
    },
    { 
      title: 'Ежегодный платеж', 
      dataIndex: 'annualPayment', 
      key: 'annualPayment',
      render: (val) => val > 0 ? `${val.toLocaleString()} ₽` : '—'
    },
    { 
      title: 'Суточный лимит', 
      dataIndex: 'dailySpendingLimit', 
      key: 'dailySpendingLimit',
      render: (val) => `${val.toLocaleString()} ₽`
    },
    { 
      title: 'Статус цель', 
      dataIndex: 'goalStatus', 
      key: 'goalStatus',
      render: (val) => `${val.toLocaleString()} ₽`
    },
  ];

  return (
    <div className="min-h-screen bg-gray-50 p-6 md:p-12 flex flex-col items-center">

      <div className="w-full max-w-7xl flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-gray-900 tracking-tight">
            Результат расчета
          </h1>
          
        </div>
        <Button 
          icon={<ArrowLeftOutlined />} 
          onClick={onBack}
          size="large"
          className="rounded-xl shadow-sm hover:border-blue-500 hover:text-blue-500"
        >
          Изменить вводные данные
        </Button>
      </div>

      <div className="w-full max-w-7xl mb-8">
        <Card className="shadow-sm rounded-xl border border-blue-100 bg-gradient-to-r from-blue-50 to-transparent">
          <Statistic
            title={<span className="text-gray-500 text-sm font-semibold uppercase tracking-wider">Дата достижения цели</span>}
            value={targetDateFormatted}
            prefix={<CalendarOutlined className="text-blue-600 mr-2" />}
            valueStyle={{ color: '#1e3a8a', fontWeight: '800', fontSize: '1.75rem' }}
          />
        </Card>
      </div>

      <div className="w-full max-w-7xl">
        <Card 
          title={<span className="text-xl font-bold text-gray-800">Подробный отчет</span>}
          className="shadow-sm rounded-xl w-full"
        >
          <Table 
            columns={columns} 
            dataSource={dataSource} 
            rowKey="date"
            pagination={{ pageSize: 15, showSizeChanger: false }} 
            bordered
            className="custom-table"
          />
        </Card>
      </div>

    </div>
  );
}

export default ReportPage;