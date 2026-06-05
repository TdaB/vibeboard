import { PRESET_GAMES } from "../config";

export interface Props {
  gameId: string;
  onChange: (gameId: string) => void;
}

export function GamePicker({ gameId, onChange }: Props) {
  return (
    <section className="card">
      <h2>Game</h2>
      <div className="row">
        <select value={gameId} onChange={(e) => onChange(e.target.value)}>
          {PRESET_GAMES.map((g) => (
            <option key={g} value={g}>
              {g}
            </option>
          ))}
        </select>
      </div>
    </section>
  );
}