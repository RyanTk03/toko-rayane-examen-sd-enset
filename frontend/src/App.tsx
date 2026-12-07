import { Navigate, Route, Routes } from "react-router-dom";
import AppLayout from "./components/AppLayout";
import Beneficiaries from "./pages/Beneficiaries";
import Chat from "./pages/Chat";
import Dashboard from "./pages/Dashboard";
import Transfers from "./pages/Transfers";

export default function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="beneficiaries" element={<Beneficiaries />} />
        <Route path="transfers" element={<Transfers />} />
        <Route path="assistant" element={<Chat />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}