(ns outdated
  (:require [antq.core :as antq]
            [clojure.java.io :as io]
            [helper.shell :as shell]
            [lread.status-line :as status]))

(defn check-clojure []
  (status/line :head "Checking Clojure deps & Github Actions")
  (with-redefs [antq/system-exit (fn [_])]
    (antq/-main)))

(defn check-nodejs []
  (status/line :head "Checking Node.js deps")
  (when (not (.exists (io/file "node_modules")))
    (status/line :detail "node_modules, not found, installing.")
    (shell/command "npm ci"))

  (let [{:keys [:exit]} (shell/command {:continue true}
                                       "npm outdated")]
    (when (zero? exit)
      (status/line :detail "All Node.js dependencies seem up to date.")
      (status/line :detail "(warning: deps are only checked against installed ./node_modules)"))))

(defn task
  [_opts]
  (check-clojure)
  (check-nodejs))
