import * as React from "react";
import { useMutation } from "@apollo/client";
import { SUBMIT_SCORE } from "../graphql/ingest";

export interface SubmitScoreFormProps {
  gameId: string;
  onSubmitted: () => void;
}

export const SubmitScoreForm = ({ gameId, onSubmitted }: SubmitScoreFormProps) => {
  const [submitScore] = useMutation(SUBMIT_SCORE);

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const form = e.target as HTMLFormElement;
    const formData = new FormData(form);
    const input = {
      gameId,
      userId: formData.get("userId") as string,
      score: parseInt(formData.get("score") as string, 10),
      displayName: formData.get("displayName") as string | undefined,
    };

    try {
      await submitScore({ variables: { input } });
      onSubmitted();
    } catch (err) {
      console.error(err);
    }
  };

  return (
    <div className="card">
      <form onSubmit={handleSubmit} className="form-grid">
        <div className="input-group">
          <label>User ID</label>
          <input name="userId" placeholder="User ID" required />
        </div>
        <div className="input-group">
          <label>Score</label>
          <input name="score" type="number" placeholder="Score" required />
        </div>
        <div className="input-group">
          <label>Display Name</label>
          <input name="displayName" placeholder="Display Name" />
        </div>
        <button type="submit" className="submit-button">Submit Score</button>
      </form>
    </div>
  );
};