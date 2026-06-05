import { gql } from "@apollo/client";

export const SUBMIT_SCORE = gql`
  mutation SubmitScore($input: SubmitScoreInput!) {
    submitScore(input: $input) {
      success
      scoreId
    }
  }
`;