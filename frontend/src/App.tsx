import { useState } from 'react'

function App() {
  const [count, setCount] = useState(0)

  return (
    <div className="min-h-screen bg-slate-900 text-white flex flex-col items-center justify-center p-6">
      <div className="max-w-md w-full bg-slate-800 p-8 rounded-2xl shadow-xl text-center border border-slate-700">
        <h1 className="text-3xl font-bold mb-2 text-indigo-400">Loja Moda Xunim</h1>
        <p className="text-slate-400 mb-6 font-medium">Estrutura Inicial Concluída</p>
        
        <div className="bg-slate-900/50 p-4 rounded-xl mb-6">
          <p className="text-slate-300 text-sm">
            Monorepo pronto para o desenvolvimento! Backend rodando com Java 21 + Spring Boot 3 no pacote <code className="text-pink-400">com.lojamoda.xunim</code>.
          </p>
        </div>

        <button 
          onClick={() => setCount((count) => count + 1)}
          className="bg-indigo-600 hover:bg-indigo-500 text-white px-6 py-2.5 rounded-lg font-semibold shadow-lg hover:shadow-indigo-500/20 transition-all active:scale-95"
        >
          Cliques: {count}
        </button>
      </div>
    </div>
  )
}

export default App
