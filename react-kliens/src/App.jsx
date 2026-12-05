import { useEffect, useState } from 'react'
import axios from 'axios'

const API = '/api/ermek'

const URES = { cimlet: '', tomeg: '', darab: '', kiadas: '', bevonas: '' }

function datum(ertek) {
  return ertek ? ertek.replaceAll('-', '.') + '.' : 'forgalomban'
}

function szam(ertek, tizedes = 0) {
  return Number(ertek).toLocaleString('hu-HU', { minimumFractionDigits: tizedes, maximumFractionDigits: tizedes })
}

function hibaSzoveg(hiba) {
  return hiba.response?.data?.hiba ?? 'A szerver nem érhető el. Kérjük, próbálja újra később.'
}

export default function App() {
  const [ermek, setErmek] = useState([])
  const [urlap, setUrlap] = useState(URES)
  const [szerkesztett, setSzerkesztett] = useState(null)
  const [uzenet, setUzenet] = useState('')
  const [hiba, setHiba] = useState('')

  async function betolt() {
    try {
      const valasz = await axios.get(API)
      setErmek(valasz.data)
    } catch (e) {
      setHiba(hibaSzoveg(e))
    }
  }

  useEffect(() => {
    betolt()
  }, [])

  function valtozas(e) {
    setUrlap({ ...urlap, [e.target.name]: e.target.value })
  }

  function megse() {
    setUrlap(URES)
    setSzerkesztett(null)
  }

  async function mentes(e) {
    e.preventDefault()
    setUzenet('')
    setHiba('')
    const adat = {
      cimlet: urlap.cimlet === '' ? null : Number(urlap.cimlet),
      tomeg: urlap.tomeg === '' ? null : Number(urlap.tomeg),
      darab: urlap.darab === '' ? null : Number(urlap.darab),
      kiadas: urlap.kiadas || null,
      bevonas: urlap.bevonas || null,
    }
    try {
      if (szerkesztett) {
        await axios.put(`${API}/${szerkesztett}`, adat)
        setUzenet('Az érme adatait módosítottuk.')
      } else {
        await axios.post(API, adat)
        setUzenet('Az új érmét felvettük.')
      }
      megse()
      betolt()
    } catch (e) {
      setHiba(hibaSzoveg(e))
    }
  }

  function szerkeszt(erme) {
    setSzerkesztett(erme.id)
    setUrlap({
      cimlet: erme.cimlet,
      tomeg: erme.tomeg,
      darab: erme.darab,
      kiadas: erme.kiadas,
      bevonas: erme.bevonas ?? '',
    })
    setUzenet('')
    setHiba('')
  }

  async function torol(erme) {
    if (!window.confirm(`Biztosan törli a ${erme.cimlet} forintos érmét (azonosító: ${erme.id})?`)) {
      return
    }
    setUzenet('')
    setHiba('')
    try {
      await axios.delete(`${API}/${erme.id}`)
      setUzenet('Az érmét töröltük.')
      if (szerkesztett === erme.id) {
        megse()
      }
      betolt()
    } catch (e) {
      setHiba(hibaSzoveg(e))
    }
  }

  return (
    <div>
      <p>
        Az 1946-os forint bevezetése óta kibocsátott forintérmék adatai a H2 adatbázisból, REST végpontokon keresztül.
        Új érmét vehet fel, a meglévőket módosíthatja vagy törölheti.
      </p>
      {uzenet && <p><strong>{uzenet}</strong></p>}
      {hiba && <p><strong>{hiba}</strong></p>}

      <h2>{szerkesztett ? `Érme módosítása (azonosító: ${szerkesztett})` : 'Új érme felvétele'}</h2>
      <form onSubmit={mentes}>
        <div className="row gtr-uniform">
          <div className="col-6 col-12-small">
            <label htmlFor="cimlet">Címlet (forint)</label>
            <input type="number" id="cimlet" name="cimlet" min="1" step="1" value={urlap.cimlet} onChange={valtozas} required />
          </div>
          <div className="col-6 col-12-small">
            <label htmlFor="tomeg">Tömeg (gramm)</label>
            <input type="number" id="tomeg" name="tomeg" min="0.01" step="0.01" value={urlap.tomeg} onChange={valtozas} required />
          </div>
          <div className="col-6 col-12-small">
            <label htmlFor="darab">Kibocsátott darabszám</label>
            <input type="number" id="darab" name="darab" min="0" step="1" value={urlap.darab} onChange={valtozas} required />
          </div>
          <div className="col-6 col-12-small">
            <label htmlFor="kiadas">Kiadás dátuma</label>
            <input type="date" id="kiadas" name="kiadas" value={urlap.kiadas} onChange={valtozas} required />
          </div>
          <div className="col-6 col-12-small">
            <label htmlFor="bevonas">Bevonás dátuma (üresen hagyva: forgalomban van)</label>
            <input type="date" id="bevonas" name="bevonas" value={urlap.bevonas} onChange={valtozas} />
          </div>
          <div className="col-12">
            <ul className="actions">
              <li><input type="submit" value={szerkesztett ? 'Módosítás mentése' : 'Felvétel'} className="primary" /></li>
              {szerkesztett && <li><input type="button" value="Mégse" onClick={megse} /></li>}
            </ul>
          </div>
        </div>
      </form>

      <h2>Forintérmék ({ermek.length} db)</h2>
      <div className="table-wrapper">
        <table className="alt">
          <thead>
            <tr>
              <th>Azonosító</th>
              <th>Címlet</th>
              <th>Tömeg</th>
              <th>Darabszám</th>
              <th>Kiadás</th>
              <th>Bevonás</th>
              <th>Műveletek</th>
            </tr>
          </thead>
          <tbody>
            {ermek.map((erme) => (
              <tr key={erme.id}>
                <td>{erme.id}</td>
                <td>{szam(erme.cimlet)} Ft</td>
                <td>{szam(erme.tomeg, 2)} g</td>
                <td>{szam(erme.darab)}</td>
                <td>{datum(erme.kiadas)}</td>
                <td>{datum(erme.bevonas)}</td>
                <td>
                  <ul className="actions small" style={{ marginBottom: 0 }}>
                    <li><button type="button" className="button small" onClick={() => szerkeszt(erme)}>Módosítás</button></li>
                    <li><button type="button" className="button small primary" onClick={() => torol(erme)}>Törlés</button></li>
                  </ul>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
